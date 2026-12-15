package christmastown.scheduling

object ReindeerScheduler:

  val StandardTeam: Seq[Reindeer] = Vector(
    Reindeer("Rudolph", 55.0, true),
    Reindeer("Comet", 44.1, true),
    Reindeer("Prancer", 43.2, true),
    Reindeer("Dasher", 42.5, true),
    Reindeer("Donner", 42.0, true),
    Reindeer("Blitzen", 41.7, true),
    Reindeer("Dancer", 41.0, true),
    Reindeer("Cupid", 40.5, true),
    Reindeer("Vixen", 39.8, true)
  )

  def formation(team: Seq[Reindeer]): Seq[Reindeer] =
    require(team.size >= 2 && team.size <= 9, s"Team size must be 2-9, got: ${team.size}")
    val formation = team.filter(_.fitForDuty).sortBy(r => (r.name != "Rudolph", -r.speed))
    require(formation.size >= 2, s"Not enough fit reindeer for duty, got: ${formation.size}")
    formation
