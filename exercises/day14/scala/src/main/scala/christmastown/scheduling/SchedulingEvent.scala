package christmastown.scheduling

/** Event type enumeration. */
enum EventType:
  case Success, Failed, Started

/** Represents a scheduling event published during the scheduling lifecycle. */
class SchedulingEvent(val eventType: EventType, formation: Seq[Reindeer]):

  /** The formation at time of event (empty when none). */
  val reindeer: Seq[Reindeer] = Option(formation).map(_.toVector).getOrElse(Vector.empty)

  val timestamp: Long = System.currentTimeMillis()

  override def toString: String = s"SchedulingEvent[type=$eventType, time=$timestamp]"
