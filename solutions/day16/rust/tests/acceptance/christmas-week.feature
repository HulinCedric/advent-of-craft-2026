Feature: Christmas week pay, as promised to the union

  Rule: Article 1, an elf on call in Christmas week is paid the on-call way, whatever run pays them

    Scenario: A day elf on call is paid twice their rate for every hour logged
      Given a day elf paid 14.00 an hour who logged 40 hours
      And the elf is on call
      When the standard run pays the elf for Christmas week
      Then the elf is paid 1120.00 on call

    Scenario: A night elf on call is paid three times their rate, even by the standard run
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf is on call
      When the standard run pays the elf for Christmas week
      Then the elf is paid 1500.00 on call

    Scenario: An elf on call with less than 11 hours of rest is refused
      Given a day elf paid 14.00 an hour who logged 40 hours
      And the elf is on call
      And the elf had 10 hours of rest
      When the peak season run pays the elf for Christmas week
      Then the elf is refused under Article 1

  Rule: Article 2, in Christmas week the standard, night shift and peak season runs pay a supplement of 0.50 per paid hour, on the first 20 paid hours

    Scenario: An elf with more than 20 paid hours gets the supplement on 20 of them
      Given a day elf paid 14.00 an hour who logged 40 hours
      When the standard run pays the elf for Christmas week
      Then the elf is paid 570.00

    Scenario: An elf with exactly 20 paid hours gets the supplement on all of them
      Given a day elf paid 14.00 an hour who logged 20 hours
      When the standard run pays the elf for Christmas week
      Then the elf is paid 290.00

    Scenario: An elf with fewer than 20 paid hours gets the supplement on every paid hour
      Given a day elf paid 14.00 an hour who logged 12 hours
      When the standard run pays the elf for Christmas week
      Then the elf is paid 174.00

    Scenario: Hours logged above the run's weekly limit are not paid hours
      Given a day elf paid 14.00 an hour who logged 44 hours
      When the standard run pays the elf for Christmas week
      Then the elf is paid 570.00

    Scenario: The supplement comes after the seasonal bonus and the night differential
      Given a night elf paid 12.50 an hour who logged 40 hours
      When the peak season run pays the elf for Christmas week
      Then the elf is paid 592.00

    Scenario: The night shift run pays the supplement too
      Given a night elf paid 12.50 an hour who logged 40 hours
      When the night shift run pays the elf for Christmas week
      Then the elf is paid 542.00

    Scenario: The supplement is not paid on overtime
      Given a day elf paid 14.00 an hour who logged 52 hours
      When the overtime run pays the elf for Christmas week
      Then the elf is paid 1092.00

    Scenario: The supplement is not paid to an elf paid under Article 1
      Given a day elf paid 14.00 an hour who logged 12 hours
      And the elf is on call
      When the standard run pays the elf for Christmas week
      Then the elf is paid 336.00 on call

  Rule: Article 3, in Christmas week the standard, night shift and peak season runs refuse an elf working nights who is not on call and had less than 8 hours of rest

    Scenario: The night shift run refuses a night elf with less than 8 hours of rest
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf had 7 hours of rest
      When the night shift run pays the elf for Christmas week
      Then the run refuses the elf for lack of night rest

    Scenario: A night elf with exactly 8 hours of rest is paid
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf had 8 hours of rest
      When the night shift run pays the elf for Christmas week
      Then the elf is paid 542.00

    Scenario: The standard run refuses a night elf with less than 8 hours of rest
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf had 7 hours of rest
      When the standard run pays the elf for Christmas week
      Then the run refuses the elf for lack of night rest

    Scenario: The peak season run refuses a night elf with less than 8 hours of rest
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf had 7 hours of rest
      When the peak season run pays the elf for Christmas week
      Then the run refuses the elf for lack of night rest

    Scenario: A night elf on call stays under Article 1
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf is on call
      And the elf had 10 hours of rest
      When the night shift run pays the elf for Christmas week
      Then the elf is refused under Article 1

    Scenario: A day elf is not concerned
      Given a day elf paid 14.00 an hour who logged 40 hours
      And the elf had 7 hours of rest
      When the standard run pays the elf for Christmas week
      Then the elf is paid 570.00

    Scenario: The overtime run does not check rest
      Given a night elf paid 12.50 an hour who logged 52 hours
      And the elf had 7 hours of rest
      When the overtime run pays the elf for Christmas week
      Then the elf is paid 1300.00

  Rule: Article 4, weeks without Christmas Eve are paid as before

    Scenario: No supplement in an ordinary week
      Given a day elf paid 14.00 an hour who logged 40 hours
      When the standard run pays the elf for an ordinary week
      Then the elf is paid 560.00

    Scenario: No night rest check in an ordinary week
      Given a night elf paid 12.50 an hour who logged 40 hours
      And the elf had 7 hours of rest
      When the night shift run pays the elf for an ordinary week
      Then the elf is paid 532.00
