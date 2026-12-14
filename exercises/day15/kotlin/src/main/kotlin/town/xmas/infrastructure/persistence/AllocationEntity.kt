package town.xmas.infrastructure.persistence

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "allocations")
class AllocationEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var zoneId: String = "",
    var zoneName: String = "",
    var litres: Int = 0,
    var priority: Int = 0,
) {
    constructor(zoneId: String, zoneName: String, litres: Int, priority: Int) :
        this(null, zoneId, zoneName, litres, priority)
}
