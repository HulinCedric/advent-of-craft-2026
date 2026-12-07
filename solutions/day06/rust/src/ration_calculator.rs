use crate::roster::{Elf, Workshop};
use crate::tank::Tank;

const CRAFTSPERSON_BASE_TENTHS: i64 = 30;
const APPRENTICE_BASE_TENTHS: i64 = 20;
const NIGHT_SHIFT_PERCENT: i64 = 150;
const LOW_STOCK_PERCENT: i64 = 30;
const SURVIVAL_FLOOR_TENTHS: i64 = 15;

pub fn daily_ration_litres(elf: &Elf, workshop: &Workshop, tank: &Tank) -> f64 {
    let mut ration_tenths = base_ration_tenths(elf);
    if !is_exempt_from_cuts(workshop) {
        ration_tenths = reduced_for_low_stock(ration_tenths, tank);
    }
    ration_tenths.max(SURVIVAL_FLOOR_TENTHS) as f64 / 10.0
}

fn base_ration_tenths(elf: &Elf) -> i64 {
    let base = if elf.role == "APPRENTICE" {
        APPRENTICE_BASE_TENTHS
    } else {
        CRAFTSPERSON_BASE_TENTHS
    };
    if elf.shift == "NIGHT" {
        base * NIGHT_SHIFT_PERCENT / 100
    } else {
        base
    }
}

fn is_exempt_from_cuts(workshop: &Workshop) -> bool {
    workshop.kind == "FORGE"
}

fn reduced_for_low_stock(ration_tenths: i64, tank: &Tank) -> i64 {
    let threshold_tenths = tank.tenths_at(LOW_STOCK_PERCENT);
    let stock_tenths = i64::from(tank.stock_litres()) * 10;
    if stock_tenths >= threshold_tenths {
        return ration_tenths;
    }
    ration_tenths * stock_tenths / threshold_tenths
}

// One test per rule of the missing-specs report, with its source.
#[cfg(test)]
mod tests {
    use super::*;

    fn workshop(name: &str, kind: &str, capacity_litres: i32) -> Workshop {
        Workshop {
            name: name.into(),
            kind: kind.into(),
            capacity_litres,
        }
    }

    fn ration_in(role: &str, shift: &str, stock: i32, workshop: &Workshop) -> Result<f64, String> {
        let elf = Elf {
            name: "Any".into(),
            workshop: workshop.name.clone(),
            role: role.into(),
            shift: shift.into(),
        };
        Tank::new(workshop.capacity_litres, stock)
            .map(|tank| daily_ration_litres(&elf, workshop, &tank))
    }

    fn ration(role: &str, shift: &str, stock: i32) -> Result<f64, String> {
        ration_in(
            role,
            shift,
            stock,
            &workshop("Toy Assembly", "ASSEMBLY", 2000),
        )
    }

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    #[test]
    fn a_craftsperson_gets_3_litres_per_shift() {
        assert_eq!(ration("CRAFTSPERSON", "DAY", 1800), Ok(3.0));
    }

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    #[test]
    fn the_night_shift_gets_50_percent_more() {
        assert_eq!(ration("CRAFTSPERSON", "NIGHT", 1800), Ok(4.5));
    }

    // Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
    #[test]
    fn an_apprentice_gets_2_litres_per_shift() {
        assert_eq!(ration("APPRENTICE", "DAY", 1800), Ok(2.0));
        assert_eq!(ration("APPRENTICE", "NIGHT", 1800), Ok(3.0));
    }

    // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
    #[test]
    fn no_reduction_at_30_percent_of_capacity_or_above() {
        assert_eq!(ration("CRAFTSPERSON", "DAY", 600), Ok(3.0));
    }

    // Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
    #[test]
    fn below_30_percent_the_ration_is_reduced_proportionally() {
        assert_eq!(ration("CRAFTSPERSON", "DAY", 300), Ok(1.5));
    }

    // Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
    #[test]
    fn the_night_bonus_is_reduced_too() {
        assert_eq!(ration("CRAFTSPERSON", "NIGHT", 300), Ok(2.2));
    }

    // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
    #[test]
    fn never_below_the_survival_floor() {
        assert_eq!(ration("CRAFTSPERSON", "DAY", 60), Ok(1.5));
        assert_eq!(ration("CRAFTSPERSON", "DAY", 0), Ok(1.5));
    }

    // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
    #[test]
    fn the_forge_is_exempt_from_the_reduction() {
        let forge = workshop("Forge", "FORGE", 5000);
        assert_eq!(ration_in("CRAFTSPERSON", "DAY", 100, &forge), Ok(3.0));
        assert_eq!(ration_in("CRAFTSPERSON", "NIGHT", 100, &forge), Ok(4.5));
    }

    // Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
    #[test]
    fn rounded_down_to_one_tenth_of_a_litre() {
        let packing_hall = workshop("Packing Hall", "PACKING", 1000);
        assert_eq!(
            ration_in("CRAFTSPERSON", "DAY", 299, &packing_hall),
            Ok(2.9)
        );
    }

    // Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
    #[test]
    fn a_negative_stock_is_refused() {
        assert!(ration("CRAFTSPERSON", "DAY", -5).is_err());
    }
}
