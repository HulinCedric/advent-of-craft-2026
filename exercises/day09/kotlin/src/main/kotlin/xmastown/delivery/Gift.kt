package xmastown.delivery

class Gift(id: String, name: String, weightInGrams: Int, digital: Boolean) {

    var id: String = id
    var name: String = name
    var weightInGrams: Int = weightInGrams
    var isDigital: Boolean = digital

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Gift) return false
        return weightInGrams == other.weightInGrams && isDigital == other.isDigital
                && id == other.id && name == other.name
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + weightInGrams
        result = 31 * result + isDigital.hashCode()
        return result
    }

    override fun toString(): String {
        return "Gift{id='" + id + "', name='" + name + "', weightInGrams=" + weightInGrams + ", digital=" + isDigital + "}"
    }
}
