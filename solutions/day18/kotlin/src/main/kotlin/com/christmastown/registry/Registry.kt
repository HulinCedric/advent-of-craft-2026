// The Chimney Registry command line (./gradlew -q run --args="...").
//   seed                                rebuild last night's registry and tonight's routes in data/
//   tidy [--dry-run] [--rules <file>]   apply the rules of tidy-rules.sql
//   undo [<run>]                        bring back the rows of one tidy run (default: the latest)
//   verify [--restore-check]            replay tonight's sleigh routes
package com.christmastown.registry

import kotlin.system.exitProcess

private fun List<String>.option(name: String): String? = indexOf(name).takeIf { it >= 0 }?.let { getOrNull(it + 1) }

fun registry(args: List<String>): Int {
    val command = args.firstOrNull()
    val rest = args.drop(1)
    return when (command) {
        "seed" -> {
            seed()
            0
        }
        "tidy" -> {
            openRegistry().use { db ->
                tidy(db, rest.option("--rules") ?: "tidy-rules.sql", "--dry-run" in rest)
            }
            0
        }
        "undo" -> {
            openRegistry().use { db -> undoTidy(db, rest.firstOrNull()) }
            0
        }
        "verify" -> {
            val routesOk = openRegistry().use { db -> replayRoutes(db) }
            val restorable = if ("--restore-check" in rest) restoreCheck(registryFile()) else true
            if (routesOk && restorable) 0 else 1
        }
        else -> {
            println("usage: registry seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]")
            if (command == null) 0 else 1
        }
    }
}

fun main(args: Array<String>) {
    val code = try {
        registry(args.toList())
    } catch (e: Exception) {
        System.err.println(e.message)
        1
    }
    exitProcess(code)
}
