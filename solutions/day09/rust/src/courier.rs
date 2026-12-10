use crate::destination::Destination;
use crate::gift::Gift;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Courier {
    Email,
    Drone,
    ClassicSleigh,
    MagicSleighForHeavyGifts,
    MagicSleighAcrossWater,
    MagicTruck,
}

impl Courier {
    pub fn ledger_code(self) -> &'static str {
        match self {
            Courier::Email => "EML",
            Courier::Drone => "DRN",
            Courier::ClassicSleigh => "SLG",
            Courier::MagicSleighForHeavyGifts | Courier::MagicSleighAcrossWater => "SLG_MAGIC",
            Courier::MagicTruck => "TRK_MAGIC",
        }
    }

    pub fn carries(self, gift: &Gift, destination: Option<&Destination>) -> bool {
        let near = destination.is_some_and(Destination::is_near_for_deliveries);
        match self {
            Courier::Email => gift.is_digital(),
            Courier::Drone => near && gift.fits_a_drone(),
            Courier::ClassicSleigh => near && gift.fits_a_classic_sleigh() && !gift.fits_a_drone(),
            Courier::MagicSleighForHeavyGifts => near && !gift.fits_a_classic_sleigh(),
            Courier::MagicSleighAcrossWater => destination.is_some_and(Destination::crosses_water),
            Courier::MagicTruck => gift.is_digital() || destination.is_some(),
        }
    }
}
