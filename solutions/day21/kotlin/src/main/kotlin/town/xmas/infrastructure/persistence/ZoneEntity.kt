package town.xmas.infrastructure.persistence

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "zones")
class ZoneEntity(
    @Id
    var id: String = "",
    var name: String = "",
    var requestedLitres: Int = 0,
    var priority: Int = 0,
)
