pub struct Tank {
    capacity_litres: i32,
    stock_litres: i32,
}

impl Tank {
    pub fn new(capacity_litres: i32, stock_litres: i32) -> Result<Self, String> {
        if stock_litres < 0 {
            return Err(format!("stock must not be negative: {stock_litres}"));
        }
        Ok(Self {
            capacity_litres,
            stock_litres,
        })
    }

    pub fn stock_litres(&self) -> i32 {
        self.stock_litres
    }

    pub fn tenths_at(&self, percent: i64) -> i64 {
        i64::from(self.capacity_litres) * percent * 10 / 100
    }
}
