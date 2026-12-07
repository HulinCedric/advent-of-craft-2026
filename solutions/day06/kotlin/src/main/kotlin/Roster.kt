enum class Role { CRAFTSPERSON, APPRENTICE }
enum class Shift { DAY, NIGHT }
enum class WorkshopKind { ASSEMBLY, FORGE, PACKING }

data class Elf(val name: String, val workshop: String, val role: Role, val shift: Shift)
data class Workshop(val name: String, val kind: WorkshopKind, val capacityLitres: Int)
