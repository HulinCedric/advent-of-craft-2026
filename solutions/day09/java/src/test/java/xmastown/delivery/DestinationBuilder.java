package xmastown.delivery;

final class DestinationBuilder {

    private int distanceKm = 120;
    private boolean crossesSea;
    private boolean crossesOcean;

    static DestinationBuilder aDestination() {
        return new DestinationBuilder();
    }

    DestinationBuilder at(int distanceKm) {
        this.distanceKm = distanceKm;
        return this;
    }

    DestinationBuilder acrossTheSea() {
        crossesSea = true;
        return this;
    }

    DestinationBuilder acrossTheOcean() {
        crossesOcean = true;
        return this;
    }

    Destination build() {
        return new Destination("City", distanceKm, crossesSea, crossesOcean);
    }
}
