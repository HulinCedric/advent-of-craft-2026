use crate::courier::Courier;
use crate::delivery_ledger::DeliveryLedger;
use crate::destination::Destination;
use crate::gift::Gift;

const COURIERS: [Courier; 6] = [
    Courier::Email,
    Courier::Drone,
    Courier::ClassicSleigh,
    Courier::MagicSleighForHeavyGifts,
    Courier::MagicSleighAcrossWater,
    Courier::MagicTruck,
];

pub struct DeliveryPlanner {
    ledger: DeliveryLedger,
    pub verbose: bool,
}

impl DeliveryPlanner {
    pub fn new(ledger: DeliveryLedger) -> DeliveryPlanner {
        DeliveryPlanner { ledger, verbose: false }
    }

    pub fn ledger(&self) -> &DeliveryLedger {
        &self.ledger
    }

    pub fn choose_delivery_method(&mut self, gift: Option<&Gift>, destination: Option<&Destination>) {
        let Some(gift) = gift else { return };
        self.record_couriers(gift, destination);
        self.report_when_skipped(gift, destination);
    }

    fn record_couriers(&mut self, gift: &Gift, destination: Option<&Destination>) {
        COURIERS
            .iter()
            .filter(|courier| courier.carries(gift, destination))
            .for_each(|courier| self.ledger.record(gift, Some(courier.ledger_code().to_string())));
    }

    fn report_when_skipped(&self, gift: &Gift, destination: Option<&Destination>) {
        if self.verbose && !Courier::MagicTruck.carries(gift, destination) {
            println!("No destination for {}, skipped", gift.id());
        }
    }
}
