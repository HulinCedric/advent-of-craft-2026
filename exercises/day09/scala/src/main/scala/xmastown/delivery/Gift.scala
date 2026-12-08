package xmastown.delivery

class Gift(private var id: String, private var name: String, private var weightInGrams: Int, private var digital: Boolean):

  def getId: String = id

  def setId(id: String): Unit = this.id = id

  def getName: String = name

  def setName(name: String): Unit = this.name = name

  def getWeightInGrams: Int = weightInGrams

  def setWeightInGrams(weightInGrams: Int): Unit = this.weightInGrams = weightInGrams

  def isDigital: Boolean = digital

  def setDigital(digital: Boolean): Unit = this.digital = digital

  override def equals(other: Any): Boolean =
    if this eq other.asInstanceOf[AnyRef] then return true
    if !other.isInstanceOf[Gift] then return false
    val that = other.asInstanceOf[Gift]
    weightInGrams == that.weightInGrams && digital == that.digital && id == that.id && name == that.name

  override def hashCode(): Int = java.util.Objects.hash(id, name, Int.box(weightInGrams), Boolean.box(digital))

  override def toString: String =
    "Gift{id='" + id + "', name='" + name + "', weightInGrams=" + weightInGrams + ", digital=" + digital + "}"
