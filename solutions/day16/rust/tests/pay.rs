use elf_payroll::pay::Pay;
use elf_payroll::week::Week;

#[test]
fn a_pay_is_rounded_half_up_to_the_cent() {
    let any_week = Week::starting(2026, 12, 7);

    assert_eq!(Pay::new("e11", any_week, 0.125, "REG").amount, 0.13);
    assert_eq!(Pay::new("e11", any_week, 0.124, "REG").amount, 0.12);
    assert_eq!(Pay::new("e11", any_week, 456.0, "REG").amount, 456.0);
}
