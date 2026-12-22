package town.xmas.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AllocationJpaRepository extends JpaRepository<AllocationEntity, Long> {}
