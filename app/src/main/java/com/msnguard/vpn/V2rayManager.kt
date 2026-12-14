package com.msnguard.vpn

import android.content.Context
import com.msnguard.vpn.shard.toShardNode
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/**
 * sobitovpn — V2Ray transport (the user's own configs).
 *
 * Se7en-Pro's "Sing-box & Xray engines": the user pastes share links
 * (vless / vmess / trojan / ss / socks / hysteria2) and/or subscription URLs,
 * one per line. On connect the list is expanded (subscriptions fetched and
 * decoded), and the configs are tried in order — the selected one first —
 * until one carries a real TCP connection. The winner runs as an xray
 * process with a SOCKS inbound on [SOCKS_PORT]; the service puts
 * ShardSocksFront + the TUN engine in front of it exactly like SHARD.
 *
 * Isolated: own port, own process, own config file. Nothing in SHARD or the
 * WARP exit sidecar is touched.
 */
object V2rayManager {
    private const val TAG = "V2Ray"
    const val SOCKS_PORT = 1840
    const val CONFIGS_PREF = "v2ray_configs"
    const val SELECTED_PREF = "v2ray_selected"
    private const val SUB_CACHE_FILE = "v2ray-sub-cache.txt"
    private const val MAX_CANDIDATES = 25

    private val running = AtomicBoolean(false)
    @Volatile private var process: Process? = null
    @Volatile var activeLabel: String = ""
        private set
    @Volatile var activeLink: String = ""
        private set
    @Volatile var lastError: String = ""
        private set

    val isRunning: Boolean get() = running.get() && process?.isAlive == true

    // ------------------------------------------------------------ storage

    fun rawConfigs(context: Context): String =
        context.profiled().getString(CONFIGS_PREF, "").orEmpty()

    fun saveConfigs(context: Context, raw: String) {
        context.profiled().edit().putString(CONFIGS_PREF, raw.trim()).apply()
    }

    fun selectedLink(context: Context): String =
        context.profiled().getString(SELECTED_PREF, "").orEmpty()

    fun select(context: Context, link: String) {
        context.profiled().edit().putString(SELECTED_PREF, link).apply()
    }

    fun hasConfigs(context: Context): Boolean =
        rawConfigs(context).lines().any { isLink(it.trim()) || isSubscription(it.trim()) }

    /** Lines the user typed that are links (not subscriptions). */
    fun localLinks(context: Context): List<String> =
        rawConfigs(context).lines().map { it.trim() }.filter { isLink(it) }

    fun summary(context: Context): String {
        val lines = rawConfigs(context).lines().map { it.trim() }
        val links = lines.count { isLink(it) }
        val subs = lines.count { isSubscription(it) }
        if (links == 0 && subs == 0) return Strings.t("No configs yet")
        return Strings.tf("%s configs · %s subscriptions", links, subs)
    }

    private fun isSubscription(line: String): Boolean =
        line.startsWith("http://", true) || line.startsWith("https://", true)

    fun isLink(line: String): Boolean {
        val l = line.lowercase()
        return l.startsWith("vless://") || l.startsWith("vmess://") || l.startsWith("trojan://") ||
            l.startsWith("ss://") || l.startsWith("socks://") || l.startsWith("socks5://") ||
            l.startsWith("hysteria2://") || l.startsWith("hy2://")
    }

    fun displayName(link: String): String {
        val frag = link.substringAfter('#', "")
        val name = runCatching { java.net.URLDecoder.decode(frag, "UTF-8") }.getOrDefault(frag)
        return name.ifBlank { link.substringBefore("://") + "://" + link.substringAfter("@", link.substringAfter("://")).take(28) }
    }

    // ------------------------------------------------------------ candidates

    /**
     * Every link the connect should try, selected first, deduplicated.
     * Subscriptions are fetched over the carrier link (our own UID is off the
     * TUN); a failed fetch falls back to the last good copy.
     */
    fun candidates(context: Context): List<String> {
        val out = LinkedHashSet<String>()
        val selected = selectedLink(context)
        if (isLink(selected)) out.add(selected)
        val subsBody = StringBuilder()
        for (raw in rawConfigs(context).lines()) {
            val line = raw.trim()
            when {
                isLink(line) -> out.add(line)
                isSubscription(line) -> fetchSubscription(line)?.let { subsBody.append(it).append('\n') }
            }
        }
        val cache = File(context.filesDir, SUB_CACHE_FILE)
        val body = if (subsBody.isNotBlank()) {
            runCatching { cache.writeText(subsBody.toString()) }
            subsBody.toString()
        } else cache.takeIf { it.exists() }?.readText().orEmpty()
        body.lines().map { it.trim() }.filter { isLink(it) }.forEach { out.add(it) }
        return out.toList()
    }

    /** Links from the subscription cache, for the picker. */
    fun cachedSubscriptionLinks(context: Context): List<String> {
        val cache = File(context.filesDir, SUB_CACHE_FILE)
        if (!cache.exists()) return emptyList()
        return cache.readText().lines().map { it.trim() }.filter { isLink(it) }
    }

    /** Fetch every subscription now (off the UI thread). Returns links found. */
    fun refreshSubscriptions(context: Context): Int {
        val body = StringBuilder()
        for (raw in rawConfigs(context).lines()) {
            val line = raw.trim()
            if (isSubscription(line)) fetchSubscription(line)?.let { body.append(it).append('\n') }
        }
        if (body.isBlank()) return cachedSubscriptionLinks(context).size
        File(context.filesDir, SUB_CACHE_FILE).writeText(body.toString())
        return body.lines().count { isLink(it.trim()) }
    }

    private fun fetchSubscription(url: String): String? = try {
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 10_000
            c.readTimeout = 15_000
            c.instanceFollowRedirects = true
            c.setRequestProperty("User-Agent", "v2rayNG/1.9")
            if (c.responseCode != 200) null else {
                val text = c.inputStream.bufferedReader().use { it.readText() }
                val decoded = com.msnguard.vpn.shard.ShardUtils.decode(text.trim())
                if (decoded.lines().any { isLink(it.trim()) }) decoded else text
            }
        } finally { c.disconnect() }
    } catch (e: Exception) {
        ConnectionLog.record("$TAG subscription fetch failed: ${e.javaClass.simpleName}")
        null
    }

    // ------------------------------------------------------------ lifecycle

    /**
     * Try candidates until one passes a TCP preflight through xray.
     * Blocks; call from the service worker.
     */
    fun start(context: Context, onProgress: ((Int, String) -> Unit)? = null): Boolean {
        stop()
        lastError = ""
        val list = candidates(context).take(MAX_CANDIDATES)
        if (list.isEmpty()) {
            lastError = "No V2Ray config — add one in Settings → V2Ray configs"
            return false
        }
        ConnectionLog.record("$TAG trying ${list.size} config(s)")
        list.forEachIndexed { i, link ->
            val name = displayName(link)
            onProgress?.invoke(10 + (60 * i / list.size), name)
            if (startOne(context, link)) {
                activeLink = link
                activeLabel = name
                ConnectionLog.record("$TAG connected via ${LogRedactor.nodeTag(name)}")
                return true
            }
        }
        if (lastError.isBlank()) lastError = "None of the V2Ray configs could carry traffic"
        return false
    }

    private fun startOne(context: Context, link: String): Boolean {
        stopProcess()
        val node = parse(link)
        if (node == null) {
            ConnectionLog.record("$TAG skip: unsupported or malformed link")
            return false
        }
        val config = ShardConfigs.tunnelConfig(context, node, "127.0.0.1", SOCKS_PORT, "warning", dialViaPort = null)
        val file = ShardConfigs.writeConfig(context, "v2ray.json", config)
        if (!launch(context, file)) return false
        if (!awaitListener(SOCKS_PORT, 8_000)) {
            ConnectionLog.record("$TAG listener never came up")
            stopProcess(); return false
        }
        running.set(true)
        if (probeTcp("www.google.com", 443, 7_000) || probeTcp("www.cloudflare.com", 443, 5_000)) return true
        ConnectionLog.record("$TAG preflight failed for ${LogRedactor.nodeTag(node.key)}")
        stopProcess()
        return false
    }

    private fun parse(raw: String): ShardNode? = try {
        val line = raw.trim().let { if (it.startsWith("hy2://", true)) "hysteria2://" + it.substring(6) else it }
        val profile = (if (line.startsWith("vmess://", ignoreCase = true))
            com.msnguard.vpn.shard.VmessFmt.parse(line)
        else com.msnguard.vpn.shard.ShardImport.parseOne(line)) ?: return null
        val parsed = profile.toShardNode()
        val node = parsed.copy(address = parsed.address.removeSurrounding("[", "]"))
        if (node.address.isBlank() || node.port !in 1..65535) null else node
    } catch (_: Exception) { null }

    private fun launch(context: Context, configFile: File): Boolean {
        val bin = File(context.applicationInfo.nativeLibraryDir, "libxray.so")
        if (!bin.exists()) { lastError = "xray binary missing"; return false }
        val pb = ProcessBuilder(bin.absolutePath, "run", "-c", configFile.absolutePath)
        pb.directory(configFile.parentFile)
        pb.redirectErrorStream(true)
        pb.environment()["HOME"] = context.filesDir.absolutePath
        pb.environment()["XRAY_LOCATION_ASSET"] = configFile.parent
        val p = try { pb.start() } catch (e: Exception) {
            lastError = "could not start xray: ${e.message}"; return false
        }
        process = p
        Thread({
            try {
                BufferedReader(InputStreamReader(p.inputStream)).forEachLine { line ->
                    if (line.isNotBlank() && !line.contains("deprecated") && !line.contains("Reading config"))
                        ConnectionLog.record("$TAG $line")
                }
            } catch (_: Exception) {}
        }, "v2ray-log").apply { isDaemon = true; start() }
        return true
    }

    private fun awaitListener(port: Int, timeoutMs: Long): Boolean {
        val deadline = android.os.SystemClock.elapsedRealtime() + timeoutMs
        while (android.os.SystemClock.elapsedRealtime() < deadline) {
            if (process?.isAlive != true) return false
            try { Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 400); return true } } catch (_: Exception) {}
            try { Thread.sleep(200) } catch (_: InterruptedException) { Thread.currentThread().interrupt(); return false }
        }
        return false
    }

    fun probeTcp(host: String, port: Int, timeoutMs: Int): Boolean = runCatching {
        val proxy = java.net.Proxy(java.net.Proxy.Type.SOCKS, InetSocketAddress("127.0.0.1", SOCKS_PORT))
        Socket(proxy).use { s ->
            s.connect(InetSocketAddress.createUnresolved(host, port), timeoutMs)
            s.isConnected
        }
    }.getOrDefault(false)

    private fun stopProcess() {
        running.set(false)
        val p = process
        process = null
        try { p?.destroy() } catch (_: Exception) {}
        try {
            if (p != null && p.isAlive && !p.waitFor(3, java.util.concurrent.TimeUnit.SECONDS)) p.destroyForcibly()
        } catch (_: Exception) {}
    }

    fun stop() {
        stopProcess()
        activeLabel = ""
        activeLink = ""
    }
}
