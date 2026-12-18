package dev.sultan.tweakdeck

import java.util.concurrent.TimeUnit

object Status {
    // LSPosed подменяет результат на true
    @JvmStatic fun moduleActive(): Boolean = false

    fun hasRoot(): Boolean = su("id").contains("uid=0")

    fun su(cmd: String): String = try {
        val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
        if (p.waitFor(15, TimeUnit.SECONDS)) p.inputStream.bufferedReader().readText()
        else { p.destroy(); "" }
    } catch (e: Exception) { "" }
}
