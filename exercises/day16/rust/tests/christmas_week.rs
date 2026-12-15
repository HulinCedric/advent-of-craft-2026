use cucumber::{World, given, then, when};
use elf_payroll::elf::Elf;
use elf_payroll::pay::Pay;
use elf_payroll::payrun::Payrun;
use elf_payroll::standard_payrun::StandardPayrun;
use elf_payroll::week::Week;

#[derive(Debug, Default, World)]
struct PayrollWorld {
    rate: f64,
    logged_hours: f64,
    on_call: bool,
    pay: Option<Pay>,
}

#[given(expr = "a day elf paid {float} an hour who logged {float} hours")]
fn a_day_elf(world: &mut PayrollWorld, rate: f64, logged_hours: f64) {
    world.rate = rate;
    world.logged_hours = logged_hours;
}

#[given("the elf is on call")]
fn the_elf_is_on_call(world: &mut PayrollWorld) {
    world.on_call = true;
}

#[when("the standard run pays the elf for Christmas week")]
fn the_standard_run_pays_for_christmas_week(world: &mut PayrollWorld) {
    let elf = Elf::new(
        "e99",
        "Sprig",
        world.rate,
        world.logged_hours,
        12.0,
        false,
        world.on_call,
    );
    world.pay = Some(StandardPayrun.pay(&elf, &christmas_week()).expect("a pay"));
}

#[then(expr = "the elf is paid {float} on call")]
fn the_elf_is_paid_on_call(world: &mut PayrollWorld, amount: f64) {
    let pay = world.pay.as_ref().expect("a pay");
    assert!(
        (pay.amount - amount).abs() < 0.001,
        "expected {amount}, got {}",
        pay.amount
    );
    assert_eq!(pay.kind, "ON-CALL");
}

fn christmas_week() -> Week {
    Week::starting(2026, 12, 21)
}

fn main() {
    futures::executor::block_on(
        PayrollWorld::cucumber()
            .fail_on_skipped()
            .run_and_exit("tests/acceptance"),
    );
}
