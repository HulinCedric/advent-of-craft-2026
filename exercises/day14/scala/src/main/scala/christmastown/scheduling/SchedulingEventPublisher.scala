package christmastown.scheduling

import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Logger
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

/** Publishes scheduling events to registered listeners.
  *
  * Thread-safe event distribution mechanism for the scheduling domain.
  *
  * Not used at the moment: no listener is registered anywhere in the application. Kept in case we need it.
  */
class SchedulingEventPublisher:

  private val logger = Logger.getLogger(classOf[SchedulingEventPublisher].getName)
  private val listeners = CopyOnWriteArrayList[SchedulingEventListener]()

  /** Registers a listener for scheduling events. */
  def registerListener(listener: SchedulingEventListener): Unit =
    require(listener != null, "Listener must not be null")
    listeners.add(listener)

  /** Unregisters a listener. */
  def unregisterListener(listener: SchedulingEventListener): Unit =
    listeners.remove(listener)

  /** Publishes an event to all registered listeners. */
  def publish(event: SchedulingEvent): Unit =
    logger.fine(s"Publishing event: $event")
    for listener <- listeners.asScala do
      try listener.onEvent(event)
      catch case NonFatal(e) => logger.warning(s"Listener failed to handle event: ${e.getMessage}")
