package town.xmas.infrastructure.secondary;

import org.springframework.stereotype.Component;
import town.xmas.application.ports.ValveController;
import town.xmas.domain.WaterAllocation;

import java.util.List;

@Component
public class ConsoleValveController implements ValveController {
    @Override
    public void apply(List<WaterAllocation> allocations) {
        allocations.forEach(allocation ->
            System.out.println("Vanne ouverte pour " + allocation.zoneName()
                + " : " + allocation.litres() + " L"));
    }
}
