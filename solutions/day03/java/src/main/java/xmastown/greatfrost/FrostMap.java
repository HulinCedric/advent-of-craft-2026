package xmastown.greatfrost;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * <p>The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
public class FrostMap {

    private static final char CRACK = 'X';

    private static final List<Step> NEIGHBOURS = List.of(
        new Step(-1, -1), new Step(-1, 0), new Step(-1, 1),
        new Step(0, -1), new Step(0, 1),
        new Step(1, -1), new Step(1, 0), new Step(1, 1));

    public static String render(char[][] frost) {
        return IntStream.range(0, frost.length)
            .mapToObj(y -> renderRow(frost, y))
            .collect(Collectors.joining("\n"));
    }

    private static String renderRow(char[][] frost, int y) {
        return IntStream.range(0, frost[y].length)
            .mapToObj(x -> renderBlock(frost, y, x))
            .collect(Collectors.joining());
    }

    private static String renderBlock(char[][] frost, int y, int x) {
        if (isCracked(frost, y, x)) {
            return String.valueOf(CRACK);
        }
        return String.valueOf(cracksAround(frost, y, x));
    }

    private static long cracksAround(char[][] frost, int y, int x) {
        return NEIGHBOURS.stream()
            .filter(step -> isCracked(frost, y + step.dy(), x + step.dx()))
            .count();
    }

    private static boolean isCracked(char[][] frost, int y, int x) {
        return isOnTheMap(frost, y, x) && frost[y][x] == CRACK;
    }

    private static boolean isOnTheMap(char[][] frost, int y, int x) {
        return y >= 0 && y < frost.length && x >= 0 && x < frost[y].length;
    }

    private record Step(int dy, int dx) {
    }
}
