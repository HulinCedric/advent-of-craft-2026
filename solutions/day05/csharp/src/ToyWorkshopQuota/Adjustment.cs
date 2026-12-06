namespace ChristmasTown.Quota;

// A workshop's signed stock adjustment: units produced (> 0) or returned (< 0).
public record Adjustment(string Workshop, int Units);
