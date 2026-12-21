package town.xmas.water

enum Need:
  case Essential, Discretionary

enum Consumer(val label: String, val need: Need):
  case Homes extends Consumer("Homes", Need.Essential)
  case Repairs extends Consumer("Repair workshop", Need.Essential)
  case Factory extends Consumer("Toy factory", Need.Discretionary)
  case AiCooling extends Consumer("AI cooling", Need.Discretionary)
