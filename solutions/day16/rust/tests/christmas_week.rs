use std::str::FromStr;

use cucumber::{Parameter, World, given, then, when};
use elf_payroll::elf::Elf;
use elf_payroll::night_shift_payrun::NightShiftPayrun;
use elf_payroll::overtime_payrun::OvertimePayrun;
use elf_payroll::pay::Pay;
use elf_payroll::payout::Payout;
use elf_payroll::payrun::Payrun;
use elf_payroll::peak_season_payrun::PeakSeasonPayrun;
use elf_payroll::standard_payrun::StandardPayrun;
use elf_payroll::week::Week;

#[derive(Debug, Parameter)]
#[param(name = "payrun", regex = "standard|night shift|peak season|overtime")]
enum Run {
    Standard,
    NightShift,
    PeakSeason,
    Overtime,
}

impl FromStr for Run {
    type Err = String;

    fn from_str(name: &str) -> Result<Self, Self::Err> {
        match name {
            "standard" => Ok(Run::Standard),
            "night shift" => Ok(Run::NightShift),
            "peak season" => Ok(Run::PeakSeason),
            "overtime" => Ok(Run::Overtime),
            other => Err(format!("no {other} run")),
        }
    }
}

impl Run {
    fn payrun(&self) -> &'static dyn Payrun {
        match self {
            Run::Standard => &StandardPayrun,
            Run::NightShift => &NightShiftPayrun,
            Run::PeakSeason => &PeakSeasonPayrun,
            Run::Overtime => &OvertimePayrun,
        }
    }
}

#[derive(Debug, World)]
struct PayrollWorld {
    rate: f64,
    logged_hours: f64,
    rest_hours: f64,
    works_nights: bool,
    on_call: bool,
    payout: Option<Payout>,
}

impl Default for PayrollWorld {
    fn default() -> Self {
        Self {
            rate: 0.0,
            logged_hours: 0.0,
            rest_hours: 12.0,
            works_nights: false,
            on_call: false,
            payout: None,
        }
    }
}

#[given(expr = "a day elf paid {float} an hour who logged {float} hours")]
fn a_day_elf(world: &mut PayrollWorld, rate: f64, logged_hours: f64) {
    world.an_elf(rate, logged_hours, false);
}

#[given(expr = "a night elf paid {float} an hour who logged {float} hours")]
fn a_night_elf(world: &mut PayrollWorld, rate: f64, logged_hours: f64) {
    world.an_elf(rate, logged_hours, true);
}

#[given("the elf is on call")]
fn the_elf_is_on_call(world: &mut PayrollWorld) {
    world.on_call = true;
}

#[given(expr = "the elf had {float} hours of rest")]
fn the_elf_had_hours_of_rest(world: &mut PayrollWorld, rest_hours: f64) {
    world.rest_hours = rest_hours;
}

#[when(expr = "the {payrun} run pays the elf for Christmas week")]
fn the_run_pays_for_christmas_week(world: &mut PayrollWorld, run: Run) {
    world.pay_for(run, Week::starting(2026, 12, 21));
}

#[when(expr = "the {payrun} run pays the elf for an ordinary week")]
fn the_run_pays_for_an_ordinary_week(world: &mut PayrollWorld, run: Run) {
    world.pay_for(run, Week::starting(2026, 12, 7));
}

#[then(expr = "the elf is paid {float}")]
fn the_elf_is_paid(world: &mut PayrollWorld, amount: f64) {
    world.should_be_paid(amount);
}

#[then(expr = "the elf is paid {float} on call")]
fn the_elf_is_paid_on_call(world: &mut PayrollWorld, amount: f64) {
    assert_eq!(world.should_be_paid(amount).kind, "ON-CALL");
}

#[then("the run refuses the elf for lack of night rest")]
fn the_run_refuses_for_lack_of_night_rest(world: &mut PayrollWorld) {
    world.should_be_refused("Not enough night rest for e99");
}

#[then("the elf is refused under Article 1")]
fn the_elf_is_refused_under_article_1(world: &mut PayrollWorld) {
    world.should_be_refused("Not enough rest for e99");
}

impl PayrollWorld {
    fn an_elf(&mut self, rate: f64, logged_hours: f64, works_nights: bool) {
        self.rate = rate;
        self.logged_hours = logged_hours;
        self.works_nights = works_nights;
    }

    fn pay_for(&mut self, run: Run, week: Week) {
        let elf = Elf::new(
            "e99",
            "Sprig",
            self.rate,
            self.logged_hours,
            self.rest_hours,
            self.works_nights,
            self.on_call,
        );
        self.payout = Some(run.payrun().payout_for(&elf, &week));
    }

    fn should_be_paid(&self, amount: f64) -> &Pay {
        match &self.payout {
            Some(Payout::Paid(pay)) => {
                assert!(
                    (pay.amount - amount).abs() < 0.001,
                    "expected {amount}, got {}",
                    pay.amount
                );
                pay
            }
            other => panic!("expected a pay, got {other:?}"),
        }
    }

    fn should_be_refused(&self, reason: &str) {
        assert_eq!(self.payout, Some(Payout::Refused(reason.to_string())));
    }
}

fn main() {
    futures::executor::block_on(
        PayrollWorld::cucumber()
            .fail_on_skipped()
            .run_and_exit("tests/acceptance"),
    );
}
