package town.xmas.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface ZoneJpaRepository : JpaRepository<ZoneEntity, String> {
    fun findByRequestedLitresGreaterThanOrderByPriorityDesc(litres: Int): List<ZoneEntity>
}
