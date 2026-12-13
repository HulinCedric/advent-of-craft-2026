use std::error::Error;
use std::fmt;

/// Raised when an argument does not satisfy its contract.
#[derive(Debug, Clone, PartialEq)]
pub struct InvalidArgument(pub String);

impl fmt::Display for InvalidArgument {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.0)
    }
}

impl Error for InvalidArgument {}
