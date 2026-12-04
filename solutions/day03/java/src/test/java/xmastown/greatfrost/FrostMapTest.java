package xmastown.greatfrost;

import static org.assertj.core.api.Assertions.assertThat;
import static xmastown.greatfrost.FrostMap.render;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The frost map of the Great Frost")
class FrostMapTest {

    @Test
    @DisplayName("counts the cracks among the eight neighbours of each block")
    void counts_the_cracks_around_each_block() {
        char[][] frost = {
            {'.', 'X', '.', '.'},
            {'.', '.', '.', 'X'},
            {'X', '.', '.', '.'}
        };

        assertThat(render(frost)).isEqualTo("""
            1X21
            222X
            X111""");
    }

    @Test
    @DisplayName("a frost without cracks is all zeros")
    void a_frost_without_cracks() {
        char[][] frost = {
            {'.', '.', '.'},
            {'.', '.', '.'}
        };

        assertThat(render(frost)).isEqualTo("""
            000
            000""");
    }

    @Test
    @DisplayName("a single block of frost has no neighbours")
    void a_single_block() {
        assertThat(render(new char[][] {{'.'}})).isEqualTo("0");
    }

    @Test
    @DisplayName("the edge of the Great Frost is not straight: rows can have different lengths")
    void rows_of_different_lengths() {
        char[][] frost = {
            {'.', 'X', '.'},
            {'X'},
            {'.', '.'}
        };

        assertThat(render(frost)).isEqualTo("""
            2X1
            X
            11""");
    }

    @Test
    @DisplayName("an empty survey gives an empty map")
    void an_empty_survey() {
        assertThat(render(new char[0][])).isEmpty();
    }
}
