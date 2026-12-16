using Town.Clock;

namespace Town.Desk;

public sealed class Painter(Board board, Beat beat)
{
    private Frame _frame = Frame.Blank();

    public void Before(DateTimeOffset @event) => Paint(beat.Before(@event));

    public Frame At(DateTimeOffset now)
    {
        Paint(beat.AtOrBefore(now));
        return _frame;
    }

    private void Paint(DateTimeOffset mark)
    {
        if (mark > _frame.PaintedAt) _frame = new Frame(mark, board.Paint(mark));
    }
}
