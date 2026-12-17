package christmastown.payroll

trait Payrun:
  def payoutFor(elf: Elf, week: Week): Payout
