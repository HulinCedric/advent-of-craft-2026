Feature: Christmas week pay, as promised to the union

  Rule: Article 1, an elf on call in Christmas week is paid the on-call way, whatever run pays them

    Scenario: A day elf on call is paid twice their rate for every hour logged
      Given a day elf paid 14.00 an hour who logged 40 hours
      And the elf is on call
      When the standard run pays the elf for Christmas week
      Then the elf is paid 1120.00 on call
