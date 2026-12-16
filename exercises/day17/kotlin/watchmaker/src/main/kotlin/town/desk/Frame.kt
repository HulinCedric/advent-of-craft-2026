package town.desk

import java.time.Instant

data class Frame(val paintedAt: Instant, val tiles: List<Tile>) {
    companion object {
        internal fun blank() = Frame(Instant.MIN, emptyList())
    }
}
