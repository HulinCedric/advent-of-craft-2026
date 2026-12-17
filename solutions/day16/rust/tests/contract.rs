use elf_payroll::elf::Elf;
use elf_payroll::night_shift_payrun::NightShiftPayrun;
use elf_payroll::overtime_payrun::OvertimePayrun;
use elf_payroll::payout::Payout;
use elf_payroll::payrun::Payrun;
use elf_payroll::peak_season_payrun::PeakSeasonPayrun;
use elf_payroll::standard_payrun::StandardPayrun;
use elf_payroll::week::Week;

#[test]
fn every_run_refuses_an_elf_without_a_valid_contract() {
    let no_contract = Elf::new("e11", "Cocoa", 0.0, 38.0, 14.0, false, false);
    let runs: [&dyn Payrun; 4] = [
        &StandardPayrun,
        &NightShiftPayrun,
        &PeakSeasonPayrun,
        &OvertimePayrun,
    ];

    for payrun in runs {
        assert_eq!(
            payrun.payout_for(&no_contract, &Week::starting(2026, 12, 7)),
            Payout::Refused("No valid contract for e11".to_string())
        );
    }
}
