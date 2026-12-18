package town

import java.util.concurrent.atomic.AtomicBoolean
import scala.collection.concurrent.TrieMap
import scala.concurrent.duration.*

/** The town archive keeps Alberon's night notes. It belongs to another team; this is a local stand-in for it. */
class TownArchive(indexedUpFront: Boolean):
  private val IndexRebuild = 800.millis

  private val notes = TrieMap.empty[String, String]
  private val indexed = AtomicBoolean(indexedUpFront)

  def notesOf(systemId: String): String = notes.getOrElse(systemId, "")

  def write(systemId: String, text: String): Unit =
    if indexed.compareAndSet(false, true) then Thread.sleep(IndexRebuild.toMillis)
    notes(systemId) = text
