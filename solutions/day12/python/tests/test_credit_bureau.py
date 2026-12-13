from decimal import Decimal

from credit_bureau import AllocationDecision, AllocationResult, CraftAllocationRequest, CreditBureau


def test_should_approve_when_elf_has_good_record():
    request = CraftAllocationRequest("Jingle", "Deluxe Train Set", Decimal(400), 12, 8, 1)

    decision = CreditBureau().evaluate(request)

    assert decision.result == AllocationResult.APPROVED


def test_should_return_full_budget_when_approved():
    request = CraftAllocationRequest("Jingle", "Deluxe Train Set", Decimal(400), 12, 8, 1)

    decision = CreditBureau().evaluate(request)

    assert decision.approved_budget == Decimal(400)


def test_should_partially_approve_when_medium_risk_and_budget_too_high():
    request = CraftAllocationRequest("Tinker", "Robotic Reindeer", Decimal(350), 3, 6, 2)

    decision = CreditBureau().evaluate(request)

    assert decision.result == AllocationResult.PARTIAL
    assert decision.approved_budget == Decimal(200)


def test_should_reject_when_elf_has_poor_record():
    request = CraftAllocationRequest("Grumble", "Experimental Snow Globe", Decimal(300), 1, 2, 2)

    decision = CreditBureau().evaluate(request)

    assert decision.result == AllocationResult.REJECTED
    assert decision.approved_budget == Decimal(0)


def test_should_reject_when_elf_delivered_nothing():
    request = CraftAllocationRequest("Grumble", "Experimental Snow Globe", Decimal(100), 2, 0, 0)

    decision = CreditBureau().evaluate(request)

    assert decision.result == AllocationResult.REJECTED


def test_should_reject_rehired_elf_on_probation_whatever_their_old_record():
    request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", Decimal(400), 0, 8, 1)

    decision = CreditBureau().evaluate(request)

    assert decision.result == AllocationResult.REJECTED
    assert decision.approved_budget == Decimal(0)


def test_should_tell_rehired_elf_they_are_on_probation():
    request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", Decimal(400), 0, 8, 1)

    decision = CreditBureau().evaluate(request)

    assert decision == AllocationDecision(
        AllocationResult.REJECTED, Decimal(0), "On probation: less than one year of service"
    )


def test_should_tell_medium_risk_elf_their_budget_was_capped():
    request = CraftAllocationRequest("Tinker", "Robotic Reindeer", Decimal(350), 3, 6, 2)

    decision = CreditBureau().evaluate(request)

    assert decision == AllocationDecision(
        AllocationResult.PARTIAL, Decimal(200), "Accepted but at medium risk, budget capped at 200"
    )


def test_should_tell_medium_risk_elf_their_cap_even_when_request_fits_under_it():
    request = CraftAllocationRequest("Tinker", "Robotic Reindeer", Decimal(150), 3, 6, 2)

    decision = CreditBureau().evaluate(request)

    assert decision == AllocationDecision(
        AllocationResult.APPROVED, Decimal(150), "Accepted but at medium risk, budget capped at 200"
    )


def test_should_not_put_elf_on_probation_after_one_year_of_service():
    request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", Decimal(400), 1, 8, 1)

    decision = CreditBureau().evaluate(request)

    assert decision == AllocationDecision(AllocationResult.APPROVED, Decimal(400))
