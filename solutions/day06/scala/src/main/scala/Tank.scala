case class Tank(capacityLitres: Int, stockLitres: Int):
  if stockLitres < 0 then
    throw new IllegalArgumentException(s"stock must not be negative: $stockLitres")

  def litresAt(share: BigDecimal): BigDecimal = share * BigDecimal(capacityLitres)
