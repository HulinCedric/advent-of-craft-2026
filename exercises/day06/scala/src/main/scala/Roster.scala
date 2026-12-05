import java.nio.file.{Files, Path}
import scala.jdk.CollectionConverters.*

enum Role:
  case CRAFTSPERSON, APPRENTICE

enum Shift:
  case DAY, NIGHT

enum WorkshopKind:
  case ASSEMBLY, FORGE, PACKING

case class Elf(name: String, workshop: String, role: Role, shift: Shift)
case class Workshop(name: String, kind: WorkshopKind, capacityLitres: Int)

case class Roster(elves: List[Elf], workshops: Map[String, Workshop])

object Roster:
  private def rows(file: String) =
    Files.readAllLines(Path.of("data", file)).asScala.toList.drop(1).map(_.split(","))

  def load(): Roster =
    val elves = rows("elves.csv").map { c =>
      Elf(c(0), c(1), Role.valueOf(c(2)), Shift.valueOf(c(3)))
    }
    val workshops = rows("workshops.csv").map { c =>
      c(0) -> Workshop(c(0), WorkshopKind.valueOf(c(1)), c(2).toInt)
    }
    Roster(elves, workshops.toMap)
