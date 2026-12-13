use rust_decimal::Decimal;

#[derive(Debug, PartialEq, Eq)]
pub enum AllocationResult {
    Approved,
    Partial,
    Rejected,
}

pub struct CraftAllocationRequest {
    pub elf_name: String,
    pub project: String,
    pub requested_budget: Decimal,
    pub years_of_service: i32,
    pub delivered_projects_last_year: i32,
    pub late_deliveries_last_year: i32,
}

#[derive(Debug, PartialEq, Eq)]
pub struct AllocationDecision {
    pub result: AllocationResult,
    pub approved_budget: Decimal,
    pub reason: String,
}

impl AllocationDecision {
    pub fn new(result: AllocationResult, approved_budget: Decimal) -> Self {
        Self::with_reason(result, approved_budget, "")
    }

    pub fn with_reason(result: AllocationResult, approved_budget: Decimal, reason: &str) -> Self {
        Self {
            result,
            approved_budget,
            reason: reason.into(),
        }
    }

    pub fn rejected(reason: &str) -> Self {
        Self::with_reason(AllocationResult::Rejected, Decimal::ZERO, reason)
    }

    pub fn partial(cap: Decimal) -> Self {
        Self::with_reason(AllocationResult::Partial, cap, &medium_risk_reason(cap))
    }

    pub fn approved_at_medium_risk(budget: Decimal, cap: Decimal) -> Self {
        Self::with_reason(AllocationResult::Approved, budget, &medium_risk_reason(cap))
    }
}

fn medium_risk_reason(cap: Decimal) -> String {
    format!("Accepted but at medium risk, budget capped at {cap}")
}

enum RiskLevel {
    Low,
    Medium,
    High,
}

const MAX_BUDGET_FOR_LOW_RISK: Decimal = Decimal::from_parts(500, 0, 0, false, 0);
const MAX_BUDGET_FOR_MEDIUM_RISK: Decimal = Decimal::from_parts(200, 0, 0, false, 0);
const MIN_DELIVERIES_FOR_GOOD_SCORE: i32 = 5;
const MAX_LATE_RATIO_FOR_GOOD_SCORE: f64 = 0.2;

pub struct CreditBureau;

impl CreditBureau {
    pub fn evaluate(&self, request: &CraftAllocationRequest) -> AllocationDecision {
        if request.years_of_service < 1 {
            return AllocationDecision::rejected("On probation: less than one year of service");
        }

        let performance_score = calculate_performance_score(request);

        let risk_level = compute_risk_level(request, performance_score);

        make_decision(request, risk_level)
    }
}

fn make_decision(request: &CraftAllocationRequest, risk_level: RiskLevel) -> AllocationDecision {
    match risk_level {
        RiskLevel::Low => {
            AllocationDecision::new(AllocationResult::Approved, request.requested_budget)
        }
        RiskLevel::Medium if request.requested_budget <= MAX_BUDGET_FOR_MEDIUM_RISK => {
            AllocationDecision::approved_at_medium_risk(
                request.requested_budget,
                MAX_BUDGET_FOR_MEDIUM_RISK,
            )
        }
        RiskLevel::Medium => AllocationDecision::partial(MAX_BUDGET_FOR_MEDIUM_RISK),
        RiskLevel::High => AllocationDecision::rejected(""),
    }
}

fn compute_risk_level(request: &CraftAllocationRequest, performance_score: f64) -> RiskLevel {
    if performance_score >= 0.8 && request.requested_budget <= MAX_BUDGET_FOR_LOW_RISK {
        RiskLevel::Low
    } else if performance_score >= 0.5 {
        RiskLevel::Medium
    } else {
        RiskLevel::High
    }
}

fn calculate_performance_score(request: &CraftAllocationRequest) -> f64 {
    if request.delivered_projects_last_year == 0 {
        return 0.0;
    }

    let late_ratio = f64::from(request.late_deliveries_last_year)
        / f64::from(request.delivered_projects_last_year);
    let delivery_score = if request.delivered_projects_last_year >= MIN_DELIVERIES_FOR_GOOD_SCORE {
        1.0
    } else {
        0.5
    };
    let punctuality_score = if late_ratio <= MAX_LATE_RATIO_FOR_GOOD_SCORE {
        1.0
    } else {
        0.0
    };
    let seniority_bonus = if request.years_of_service >= 10 {
        0.2
    } else {
        0.0
    };

    (delivery_score + punctuality_score) / 2.0 + seniority_bonus
}
