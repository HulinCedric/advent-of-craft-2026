package town.xmas.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneJpaRepository extends JpaRepository<ZoneEntity, String> {
    List<ZoneEntity> findByRequestedLitresGreaterThanOrderByPriorityDesc(int litres);
}
