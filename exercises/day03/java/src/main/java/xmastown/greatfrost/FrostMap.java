package xmastown.greatfrost;

/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * <p>The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
public class FrostMap {

    public static String render(char[][] frost) {
        StringBuilder map = new StringBuilder();
        for (int y = 0; y < frost.length; y++) {
            for (int x = 0; x < frost[y].length; x++) {
                if (frost[y][x] == 'X') {
                    map.append('X');
                } else {
                    int cracks = 0;
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            if (dy != 0 || dx != 0) {
                                int ny = y + dy;
                                int nx = x + dx;
                                if (ny >= 0 && ny < frost.length) {
                                    if (nx >= 0 && nx < frost[ny].length) {
                                        if (frost[ny][nx] == 'X') {
                                            cracks++;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    map.append((char) ('0' + cracks));
                }
            }
            if (y < frost.length - 1) {
                map.append('\n');
            }
        }
        return map.toString();
    }
}
