package christmastown.payroll

enum Payout:
  case Paid(pay: Pay)
  case Refused(reason: String)
