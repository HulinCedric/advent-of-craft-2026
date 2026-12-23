namespace XmasTown.Water;

public enum Consumer
{
    Homes,
    Repairs,
    Factory,
    AiCooling
}

public static class ConsumerDetails
{
    extension(Consumer consumer)
    {
        public string Label => consumer switch
        {
            Consumer.Homes => "Homes",
            Consumer.Repairs => "Repair workshop",
            Consumer.Factory => "Toy factory",
            Consumer.AiCooling => "AI cooling",
            _ => throw new ArgumentOutOfRangeException(nameof(consumer))
        };

        public Need Need => consumer switch
        {
            Consumer.Homes => Need.Essential,
            Consumer.Repairs => Need.Essential,
            Consumer.Factory => Need.Discretionary,
            Consumer.AiCooling => Need.Discretionary,
            _ => throw new ArgumentOutOfRangeException(nameof(consumer))
        };
    }
}
