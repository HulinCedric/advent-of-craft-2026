package town.xmas.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "allocations")
public class AllocationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String zoneId;
    private String zoneName;
    private int litres;
    private int priority;

    protected AllocationEntity() {}

    public AllocationEntity(String zoneId, String zoneName, int litres, int priority) {
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.litres = litres;
        this.priority = priority;
    }

    public Long getId() { return id; }
}
