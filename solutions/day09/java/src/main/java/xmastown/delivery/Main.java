package xmastown.delivery;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        DeliveryLedger ledger = new DeliveryLedger(LocalDate.of(2026, 12, 24));
        DeliveryPlanner planner = new DeliveryPlanner(ledger);
        planner.setVerbose(true);

        planner.chooseDeliveryMethod(new Gift("G001", "Wooden train", 1200, false), new Destination("Rovaniemi", 120, false, false));
        planner.chooseDeliveryMethod(new Gift("G002", "Snow globe", 800, false), new Destination("Montréal", 4200, false, true));
        planner.chooseDeliveryMethod(new Gift("G003", "Video game", 0, true), null);
        planner.chooseDeliveryMethod(new Gift("G004", "Rocking horse", 32000, false), new Destination("Tromsø", 380, false, false));

        ledger.lines().forEach(System.out::println);
        System.out.println(ledger.countByCode());
    }
}
