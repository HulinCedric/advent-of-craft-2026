use crate::delivery_ledger::DeliveryLedger;
use crate::delivery_manager_helper::DeliveryManagerHelper;
use crate::destination::Destination;
use crate::gift::Gift;

pub struct DeliveryPlanner {
    ledger: DeliveryLedger,
    pub verbose: bool,
}

impl DeliveryPlanner {
    pub fn new(ledger: DeliveryLedger) -> DeliveryPlanner {
        DeliveryPlanner {
            ledger: ledger,
            verbose: false,
        }
    }

    pub fn ledger(&self) -> &DeliveryLedger {
        &self.ledger
    }

    pub fn choose_delivery_method(&mut self, gift: Option<&Gift>, destination: Option<&Destination>) {
        if gift.is_some() {
            let gift = gift.unwrap();
            if gift.is_digital() {
                let code = DeliveryManagerHelper::code_for(Some(DeliveryManagerHelper::EMAIL));
                if code.is_some() {
                    self.ledger.record(gift, code);
                }
            }
            if destination.is_some() {
                let destination = destination.unwrap();
                if destination.get_distance_km() <= DeliveryManagerHelper::NEAR_LIMIT_KM {
                    if DeliveryManagerHelper::is_heavy(gift) {
                        self.ledger.record(gift, DeliveryManagerHelper::code_for(Some(DeliveryManagerHelper::MAGIC_SLEIGH)));
                    } else {
                        self.ledger.record(gift, DeliveryManagerHelper::code_for(Some(DeliveryManagerHelper::CLASSIC_SLEIGH)));
                    }
                }
                if DeliveryManagerHelper::is_water(destination) {
                    self.ledger.record(gift, DeliveryManagerHelper::code_for(Some(DeliveryManagerHelper::MAGIC_SLEIGH)));
                }
            } else {
                if !gift.is_digital() {
                    if self.verbose {
                        println!("No destination for {}, skipped", gift.get_id());
                    }
                    return;
                }
            }
            self.ledger.record(gift, DeliveryManagerHelper::code_for(Some(DeliveryManagerHelper::MAGIC_TRUCK)));
        }
    }
}
