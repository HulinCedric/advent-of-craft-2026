package xmastown.delivery;

import java.util.Objects;

public class Gift {

    private String id;
    private String name;
    private int weightInGrams;
    private boolean digital;

    public Gift(String id, String name, int weightInGrams, boolean digital) {
        this.id = id;
        this.name = name;
        this.weightInGrams = weightInGrams;
        this.digital = digital;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWeightInGrams() {
        return weightInGrams;
    }

    public void setWeightInGrams(int weightInGrams) {
        this.weightInGrams = weightInGrams;
    }

    public boolean isDigital() {
        return digital;
    }

    public void setDigital(boolean digital) {
        this.digital = digital;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Gift)) return false;
        Gift gift = (Gift) o;
        return weightInGrams == gift.weightInGrams && digital == gift.digital
                && Objects.equals(id, gift.id) && Objects.equals(name, gift.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, weightInGrams, digital);
    }

    @Override
    public String toString() {
        return "Gift{id='" + id + "', name='" + name + "', weightInGrams=" + weightInGrams + ", digital=" + digital + "}";
    }
}
