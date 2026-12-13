use std::fs;
use std::path::PathBuf;

fn path(name: &str) -> PathBuf {
    PathBuf::from(env!("CARGO_MANIFEST_DIR")).join("tests").join(name)
}

#[test]
fn main_prints_the_approved_formation() {
    let mut buffer = Vec::new();
    reindeer_scheduling::print_formation(&mut buffer).unwrap();
    let received = String::from_utf8(buffer).unwrap().replace("\r\n", "\n");
    let approved = fs::read_to_string(path("formation.approved.txt")).unwrap().replace("\r\n", "\n");
    if approved != received {
        fs::write(path("formation.received.txt"), &received).unwrap();
    } else {
        let _ = fs::remove_file(path("formation.received.txt"));
    }
    assert_eq!(received, approved);
}
