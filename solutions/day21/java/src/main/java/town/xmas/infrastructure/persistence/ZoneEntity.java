package town.xmas.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "zones")
public class ZoneEntity {
    @Id
    private String id;
    private String name;
    private int requestedLitres;
    private int priority;

    protected ZoneEntity() {}

    public ZoneEntity(String id, String name, int requestedLitres, int priority) {
        this.id = id;
        this.name = name;
        this.requestedLitres = requestedLitres;
        this.priority = priority;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getRequestedLitres() { return requestedLitres; }
    public int getPriority() { return priority; }
}
