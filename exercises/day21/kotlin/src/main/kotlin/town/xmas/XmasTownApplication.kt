package town.xmas

import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import town.xmas.infrastructure.persistence.ZoneEntity
import town.xmas.infrastructure.persistence.ZoneJpaRepository

@SpringBootApplication
class XmasTownApplication {
    @Bean
    fun seedZones(zones: ZoneJpaRepository): CommandLineRunner =
        CommandLineRunner {
            if (zones.count() == 0L) {
                zones.save(ZoneEntity("decorations", "Atelier de décorations", 40, 0))
                zones.save(ZoneEntity("network-repair", "Atelier de réparation du réseau", 20, 1))
            }
        }
}

fun main(args: Array<String>) {
    runApplication<XmasTownApplication>(*args)
}
