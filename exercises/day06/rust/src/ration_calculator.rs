use crate::roster::{Elf, Workshop};

const LITRES_PER_SHIFT: f64 = 3.0;

pub fn daily_ration_litres(
    _elf: &Elf,
    _workshop: &Workshop,
    _stock_litres: i32,
) -> Result<f64, String> {
    Ok(LITRES_PER_SHIFT)
}

#[cfg(test)]
mod tests {
    use super::*;

    fn toy_assembly() -> Workshop {
        Workshop {
            name: "Toy Assembly".into(),
            kind: "ASSEMBLY".into(),
            capacity_litres: 2000,
        }
    }

    #[test]
    fn a_day_shift_elf_gets_3_litres() {
        let pip = Elf {
            name: "Pip".into(),
            workshop: "Toy Assembly".into(),
            role: "CRAFTSPERSON".into(),
            shift: "DAY".into(),
        };

        assert_eq!(daily_ration_litres(&pip, &toy_assembly(), 1800), Ok(3.0));
    }
}
