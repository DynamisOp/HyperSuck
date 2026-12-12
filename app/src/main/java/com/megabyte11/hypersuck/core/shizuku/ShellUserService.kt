package com.megabyte11.hypersuck.core.shizuku

import com.megabyte11.hypersuck.shizuku.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.system.exitProcess

/**
 * Privileged Shizuku UserService (runs as UID 2000 ADB shell).
 * Bound with daemon(false) so it terminates immediately when HyperSuck closes.
 */
class ShellUserService : IShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun runCommand(command: String?): String {
        if (command.isNullOrBlank()) return "EXIT:-1\nOUT:\nERR:Empty command"
        return try {
            val process = ProcessBuilder("sh", "-c", command).start()
            val stdout = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val stderr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val exitCode = process.waitFor()
            "EXIT:$exitCode\n<<<OUT>>>\n$stdout\n<<<ERR>>>\n$stderr"
        } catch (t: Throwable) {
            "EXIT:-1\n<<<OUT>>>\n\n<<<ERR>>>\n${t.javaClass.simpleName}: ${t.message}"
        }
    }
}
