package town.desk

import town.Station
import town.history.Level

data class Tile(val station: Station, val level: Level, val recipient: String) {
    val label: String get() = "$level@$recipient"
}
