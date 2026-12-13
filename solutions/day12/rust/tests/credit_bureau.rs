use rust_decimal::Decimal;
use workshop_credit_bureau::{
    AllocationDecision, AllocationResult, CraftAllocationRequest, CreditBureau,
};

fn good_record() -> CraftAllocationRequest {
    CraftAllocationRequest {
        elf_name: "Jingle".into(),
        project: "Deluxe Train Set".into(),
        requested_budget: Decimal::from(400),
        years_of_service: 12,
        delivered_projects_last_year: 8,
        late_deliveries_last_year: 1,
    }
}

#[test]
fn should_approve_when_elf_has_good_record() {
    let decision = CreditBureau.evaluate(&good_record());

    assert_eq!(decision.result, AllocationResult::Approved);
}

#[test]
fn should_return_full_budget_when_approved() {
    let decision = CreditBureau.evaluate(&good_record());

    assert_eq!(decision.approved_budget, Decimal::from(400));
}

#[test]
fn should_partially_approve_when_medium_risk_and_budget_too_high() {
    let request = CraftAllocationRequest {
        elf_name: "Tinker".into(),
        project: "Robotic Reindeer".into(),
        requested_budget: Decimal::from(350),
        years_of_service: 3,
        delivered_projects_last_year: 6,
        late_deliveries_last_year: 2,
    };

    let decision = CreditBureau.evaluate(&request);

    assert_eq!(decision.result, AllocationResult::Partial);
    assert_eq!(decision.approved_budget, Decimal::from(200));
}

#[test]
fn should_reject_when_elf_has_poor_record() {
    let request = CraftAllocationRequest {
        elf_name: "Grumble".into(),
        project: "Experimental Snow Globe".into(),
        requested_budget: Decimal::from(300),
        years_of_service: 1,
        delivered_projects_last_year: 2,
        late_deliveries_last_year: 2,
    };

    let decision = CreditBureau.evaluate(&request);

    assert_eq!(decision.result, AllocationResult::Rejected);
    assert_eq!(decision.approved_budget, Decimal::ZERO);
}

#[test]
fn should_reject_when_elf_delivered_nothing() {
    let request = CraftAllocationRequest {
        elf_name: "Grumble".into(),
        project: "Experimental Snow Globe".into(),
        requested_budget: Decimal::from(100),
        years_of_service: 2,
        delivered_projects_last_year: 0,
        late_deliveries_last_year: 0,
    };

    let decision = CreditBureau.evaluate(&request);

    assert_eq!(decision.result, AllocationResult::Rejected);
}

fn rehired_elf(years_of_service: i32) -> CraftAllocationRequest {
    CraftAllocationRequest {
        elf_name: "Sprocket".into(),
        project: "Clockwork Nutcracker".into(),
        requested_budget: Decimal::from(400),
        years_of_service,
        delivered_projects_last_year: 8,
        late_deliveries_last_year: 1,
    }
}

fn medium_risk_elf(requested_budget: i64) -> CraftAllocationRequest {
    CraftAllocationRequest {
        elf_name: "Tinker".into(),
        project: "Robotic Reindeer".into(),
        requested_budget: Decimal::from(requested_budget),
        years_of_service: 3,
        delivered_projects_last_year: 6,
        late_deliveries_last_year: 2,
    }
}

#[test]
fn should_reject_rehired_elf_on_probation_whatever_their_old_record() {
    let decision = CreditBureau.evaluate(&rehired_elf(0));

    assert_eq!(decision.result, AllocationResult::Rejected);
    assert_eq!(decision.approved_budget, Decimal::ZERO);
}

#[test]
fn should_tell_rehired_elf_they_are_on_probation() {
    let decision = CreditBureau.evaluate(&rehired_elf(0));

    assert_eq!(
        decision,
        AllocationDecision::with_reason(
            AllocationResult::Rejected,
            Decimal::ZERO,
            "On probation: less than one year of service"
        )
    );
}

#[test]
fn should_tell_medium_risk_elf_their_budget_was_capped() {
    let decision = CreditBureau.evaluate(&medium_risk_elf(350));

    assert_eq!(
        decision,
        AllocationDecision::with_reason(
            AllocationResult::Partial,
            Decimal::from(200),
            "Accepted but at medium risk, budget capped at 200"
        )
    );
}

#[test]
fn should_tell_medium_risk_elf_their_cap_even_when_request_fits_under_it() {
    let decision = CreditBureau.evaluate(&medium_risk_elf(150));

    assert_eq!(
        decision,
        AllocationDecision::with_reason(
            AllocationResult::Approved,
            Decimal::from(150),
            "Accepted but at medium risk, budget capped at 200"
        )
    );
}

#[test]
fn should_not_put_elf_on_probation_after_one_year_of_service() {
    let decision = CreditBureau.evaluate(&rehired_elf(1));

    assert_eq!(
        decision,
        AllocationDecision::new(AllocationResult::Approved, Decimal::from(400))
    );
}
