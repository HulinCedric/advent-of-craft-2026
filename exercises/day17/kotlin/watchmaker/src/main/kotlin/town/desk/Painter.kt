package town.desk

import java.time.Instant
import town.clock.Beat

class Painter(private val board: Board, private val beat: Beat) {
    private var frame = Frame.blank()

    fun before(event: Instant) = paint(beat.before(event))

    fun at(now: Instant): Frame {
        paint(beat.atOrBefore(now))
        return frame
    }

    private fun paint(mark: Instant) {
        if (mark.isAfter(frame.paintedAt)) {
            frame = Frame(mark, board.paint(mark))
        }
    }
}
