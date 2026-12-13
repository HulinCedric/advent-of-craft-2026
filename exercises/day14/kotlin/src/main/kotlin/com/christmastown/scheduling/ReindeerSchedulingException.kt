package com.christmastown.scheduling

/**
 * Base exception for all reindeer scheduling failures.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
open class ReindeerSchedulingException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
