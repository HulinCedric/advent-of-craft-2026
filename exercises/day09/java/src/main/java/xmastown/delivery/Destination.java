package xmastown.delivery;

import java.util.Objects;

public class Destination {

    private String city;
    private int distanceKm;
    private boolean crossesSea;
    private boolean crossesOcean;

    public Destination(String city, int distanceKm, boolean crossesSea, boolean crossesOcean) {
        this.city = city;
        this.distanceKm = distanceKm;
        this.crossesSea = crossesSea;
        this.crossesOcean = crossesOcean;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(int distanceKm) {
        this.distanceKm = distanceKm;
    }

    public boolean isCrossesSea() {
        return crossesSea;
    }

    public void setCrossesSea(boolean crossesSea) {
        this.crossesSea = crossesSea;
    }

    public boolean isCrossesOcean() {
        return crossesOcean;
    }

    public void setCrossesOcean(boolean crossesOcean) {
        this.crossesOcean = crossesOcean;
    }

    public boolean isNear() {
        return distanceKm < 500;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Destination)) return false;
        Destination that = (Destination) o;
        return distanceKm == that.distanceKm && crossesSea == that.crossesSea
                && crossesOcean == that.crossesOcean && Objects.equals(city, that.city);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city, distanceKm, crossesSea, crossesOcean);
    }
}
