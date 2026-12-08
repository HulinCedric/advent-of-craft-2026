package xmastown.delivery;

import java.time.LocalDate;
import java.util.*;

public class DeliveryLedger {

    private final LocalDate night;
    private final List<String> lines = new ArrayList<>();

    public DeliveryLedger(LocalDate night) {
        this.night = night;
    }

    public void record(Gift gift, String code) {
        if (code == null) {
            return;
        }
        lines.add(night + ";" + gift.getId() + ";" + code);
    }

    public List<String> lines() {
        return Collections.unmodifiableList(lines);
    }

    public String findLastCode(String giftId) {
        String last = null;
        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts[1].equals(giftId)) {
                last = parts[2];
            }
        }
        return last;
    }

    public Map<String, Integer> countByCode() {
        Map<String, Integer> counts = new TreeMap<>();
        for (String line : lines) {
            String code = line.split(";")[2];
            counts.put(code, counts.getOrDefault(code, 0) + 1);
        }
        return counts;
    }
}
