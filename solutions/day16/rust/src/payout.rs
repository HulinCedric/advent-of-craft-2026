use crate::pay::Pay;

#[derive(Debug, Clone, PartialEq)]
pub enum Payout {
    Paid(Pay),
    Refused(String),
}
