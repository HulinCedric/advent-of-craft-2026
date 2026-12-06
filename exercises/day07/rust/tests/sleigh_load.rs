use sleigh_loading_bay::gift::Gift;
use sleigh_loading_bay::sleigh_load::print_load;

fn capture(gifts: &[Gift]) -> String {
    let mut buffer = Vec::new();
    print_load(gifts, &mut buffer);
    String::from_utf8(buffer).unwrap()
}

#[test]
fn lists_each_gift_then_reports_ok() {
    let out = capture(&[Gift::new("train", 2.5), Gift::new("bike", 12.0)]);

    assert_eq!("train 2.5kg\nbike 12.0kg\nOK 14.5\n", out);
}

#[test]
fn reports_overload_above_the_limit() {
    let out = capture(&[Gift::new("piano", 300.0), Gift::new("anvil", 201.0)]);

    assert_eq!("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n", out);
}

#[test]
fn exactly_the_limit_is_still_ok() {
    let out = capture(&[Gift::new("piano", 500.0)]);

    assert_eq!("piano 500.0kg\nOK 500.0\n", out);
}
