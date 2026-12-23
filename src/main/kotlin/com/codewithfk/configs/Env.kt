package com.codewithfk.configs

import java.io.File

/** Settings from environment variables or, for local development, from the .env file. */
object Env {
    private val file: Map<String, String> = File(".env").takeIf { it.isFile }?.readLines().orEmpty()
        .map { it.trim() }
        .filter { !it.startsWith("#") && '=' in it }
        .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }

    /** The value of [name], or null if it isn't set. Environment variables win over the file. */
    operator fun get(name: String): String? =
        System.getenv(name)?.takeIf { it.isNotBlank() } ?: file[name]?.takeIf { it.isNotBlank() }

    fun require(name: String): String =
        get(name) ?: error("$name is not set. Set it as an environment variable or in .env (see .env.example).")
}
