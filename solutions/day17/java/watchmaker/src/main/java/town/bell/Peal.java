package town.bell;

public record Peal(String tower, String pattern, int rounds) {
    public String score() {
        return (pattern + " ").repeat(rounds).strip();
    }
}
