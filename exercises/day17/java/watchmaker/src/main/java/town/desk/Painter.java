package town.desk;

import java.time.Instant;
import town.clock.Beat;

public final class Painter {
    private final Board board;
    private final Beat beat;
    private Frame frame = Frame.blank();

    public Painter(Board board, Beat beat) {
        this.board = board;
        this.beat = beat;
    }

    public void before(Instant event) {
        paint(beat.before(event));
    }

    public Frame at(Instant now) {
        paint(beat.atOrBefore(now));
        return frame;
    }

    private void paint(Instant mark) {
        if (mark.isAfter(frame.paintedAt())) {
            frame = new Frame(mark, board.paint(mark));
        }
    }
}
