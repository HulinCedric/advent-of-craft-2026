package christmastown.scheduling

/** Factory for creating [[Reindeer]] instances.
  *
  * Centralizes reindeer creation logic for the Christmas Town domain.
  */
object ReindeerFactory:

  /** Creates the full standard team of nine reindeer, as an immutable sequence. */
  def createStandardTeam(): Seq[Reindeer] =
    Vector(
      create("Rudolph", 55.0, isLead = true),
      create("Dasher", 42.5, isLead = false),
      create("Dancer", 41.0, isLead = false),
      create("Prancer", 43.2, isLead = false),
      create("Vixen", 39.8, isLead = false),
      create("Comet", 44.1, isLead = false),
      create("Cupid", 40.5, isLead = false),
      create("Donner", 42.0, isLead = false),
      create("Blitzen", 41.7, isLead = false)
    )

  private def create(name: String, speed: Double, isLead: Boolean): Reindeer =
    val builder = ReindeerBuilder
      .aReindeer()
      .withIdentifier(s"R-$name")
      .withName(name)
      .withSpeedRating(speed)
    if isLead then builder.asLeadReindeer()
    builder.build()
