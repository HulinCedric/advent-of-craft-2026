use crate::destination::Destination;
use crate::gift::Gift;

pub struct DeliveryManagerHelper;

impl DeliveryManagerHelper {
    pub const EMAIL: &'static str = "EMAIL";
    pub const CLASSIC_SLEIGH: &'static str = "CLASSIC_SLEIGH";
    pub const MAGIC_SLEIGH: &'static str = "MAGIC_SLEIGH";
    pub const MAGIC_TRUCK: &'static str = "MAGIC_TRUCK";

    pub const NEAR_LIMIT_KM: i32 = 500;
    pub const MAX_CLASSIC_SLEIGH_WEIGHT: i32 = 30000;

    // Converts a delivery mode into its short code
    pub fn code_for(mode: Option<&str>) -> Option<String> {
        if mode.is_none() {
            return None;
        }
        match mode.unwrap() {
            DeliveryManagerHelper::EMAIL => Some("EML".to_string()),
            DeliveryManagerHelper::CLASSIC_SLEIGH => Some("SLG".to_string()),
            DeliveryManagerHelper::MAGIC_SLEIGH => Some("SLG_MAGIC".to_string()),
            DeliveryManagerHelper::MAGIC_TRUCK => Some("TRK_MAGIC".to_string()),
            _ => None,
        }
    }

    pub fn is_heavy(gift: &Gift) -> bool {
        gift.get_weight_in_grams() > DeliveryManagerHelper::MAX_CLASSIC_SLEIGH_WEIGHT
    }

    pub fn is_water(destination: &Destination) -> bool {
        destination.is_crosses_sea() || destination.is_crosses_ocean()
    }
}
