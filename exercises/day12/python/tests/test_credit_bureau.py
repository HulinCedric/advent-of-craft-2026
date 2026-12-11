from decimal import Decimal

from credit_bureau import AllocationResult, CraftAllocationRequest, CreditBureau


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
