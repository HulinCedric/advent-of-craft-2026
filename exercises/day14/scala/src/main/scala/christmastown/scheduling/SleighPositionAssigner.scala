package christmastown.scheduling

/** Strategy for assigning reindeer to sleigh positions.
  *
  * Encapsulates the logic for determining which reindeer occupies which position in the sleigh formation.
  */
trait SleighPositionAssigner:

  /** Assigns reindeer to sleigh positions.
    *
    * @return
    *   an ordered sequence where index corresponds to position (0 = lead)
    * @throws SleighCapacityException
    *   if the team size is invalid
    */
  def assignPositions(reindeer: Seq[Reindeer]): Seq[Reindeer]
