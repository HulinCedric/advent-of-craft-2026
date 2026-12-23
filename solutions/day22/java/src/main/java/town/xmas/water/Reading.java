package town.xmas.water;

/** What a consumer's meter recorded last night, in litres. */
public record Reading(Consumer consumer, int litres) {
}
