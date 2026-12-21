package town.xmas.water

enum class Consumer(val label: String, val need: Need) {
    HOMES("Homes", Need.ESSENTIAL),
    REPAIRS("Repair workshop", Need.ESSENTIAL),
    FACTORY("Toy factory", Need.DISCRETIONARY),
    AI_COOLING("AI cooling", Need.DISCRETIONARY),
}

enum class Need {
    ESSENTIAL,
    DISCRETIONARY,
}
