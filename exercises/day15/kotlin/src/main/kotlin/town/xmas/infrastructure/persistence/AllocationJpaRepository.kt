package town.xmas.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface AllocationJpaRepository : JpaRepository<AllocationEntity, Long>
