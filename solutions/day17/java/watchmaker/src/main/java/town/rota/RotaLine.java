package town.rota;

import java.time.LocalTime;

record RotaLine(LocalTime from, LocalTime to, String clerk) {
    boolean covers(LocalTime time) {
        if (from.isBefore(to)) return !time.isBefore(from) && time.isBefore(to);
        return !time.isBefore(from) || time.isBefore(to);
    }
}
