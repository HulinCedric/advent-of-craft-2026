package town.xmas;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import town.xmas.infrastructure.persistence.AllocationJpaRepository;
import town.xmas.infrastructure.persistence.ZoneEntity;
import town.xmas.infrastructure.persistence.ZoneJpaRepository;

@SpringBootApplication
public class XmasTownApplication {
    public static void main(String[] args) {
        SpringApplication.run(XmasTownApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(ZoneJpaRepository zones, AllocationJpaRepository allocations) {
        return args -> {
            if (zones.count() == 0) {
                zones.save(new ZoneEntity("decorations", "Atelier de decorations", 40, 0));
                zones.save(new ZoneEntity("network-repair", "Atelier de réparation du réseau", 20, 1));
            }
        };
    }
}
