package christmastown.scheduling

/** Base exception for all reindeer scheduling failures. */
class ReindeerSchedulingException(message: String, cause: Throwable = null) extends RuntimeException(message, cause)
