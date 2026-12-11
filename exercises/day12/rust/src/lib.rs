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

pub struct AllocationDecision {
    pub result: AllocationResult,
    pub approved_budget: Decimal,
}

const MAX_BUDGET_FOR_LOW_RISK: Decimal = Decimal::from_parts(500, 0, 0, false, 0);
const MAX_BUDGET_FOR_MEDIUM_RISK: Decimal = Decimal::from_parts(200, 0, 0, false, 0);
const MIN_DELIVERIES_FOR_GOOD_SCORE: i32 = 5;
const MAX_LATE_RATIO_FOR_GOOD_SCORE: f64 = 0.2;

pub struct CreditBureau;

impl CreditBureau {
    pub fn evaluate(&self, request: &CraftAllocationRequest) -> AllocationDecision {
        let performance_score: f64;
        if request.delivered_projects_last_year == 0 {
            performance_score = 0.0;
        } else {
            let late_ratio = f64::from(request.late_deliveries_last_year)
                / f64::from(request.delivered_projects_last_year);
            let delivery_score =
                if request.delivered_projects_last_year >= MIN_DELIVERIES_FOR_GOOD_SCORE {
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

            performance_score = (delivery_score + punctuality_score) / 2.0 + seniority_bonus;
        }

        let risk_level: &str;
        if performance_score >= 0.8 && request.requested_budget <= MAX_BUDGET_FOR_LOW_RISK {
            risk_level = "LOW";
        } else {
            if performance_score >= 0.5 {
                risk_level = "MEDIUM";
            } else {
                risk_level = "HIGH";
            }
        }

        match risk_level {
            "LOW" => AllocationDecision {
                result: AllocationResult::Approved,
                approved_budget: request.requested_budget,
            },
            "MEDIUM" if request.requested_budget <= MAX_BUDGET_FOR_MEDIUM_RISK => {
                AllocationDecision {
                    result: AllocationResult::Approved,
                    approved_budget: request.requested_budget,
                }
            }
            "MEDIUM" => AllocationDecision {
                result: AllocationResult::Partial,
                approved_budget: MAX_BUDGET_FOR_MEDIUM_RISK,
            },
            _ => AllocationDecision {
                result: AllocationResult::Rejected,
                approved_budget: Decimal::ZERO,
            },
        }
    }
}
