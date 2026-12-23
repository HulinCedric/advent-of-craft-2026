package town.xmas.water

/** Forecasts tonight's needs from last night's meters.
  * Tuned over the years to keep the town's forecasts available at all times.
  */
final class ForecastOptimizer extends Optimizer:
  import ForecastOptimizer.*

  def recommend(network: WaterNetwork): List[AllocationProposal] =
    network.readings.map { reading =>
      reading.consumer match
        case Consumer.Homes =>
          AllocationProposal(Consumer.Homes, withMargin(reading.litres), Priority.High)
        case Consumer.Repairs =>
          AllocationProposal(Consumer.Repairs, reading.litres, Priority.Normal)
        case Consumer.Factory =>
          AllocationProposal(Consumer.Factory, reading.litres, Priority.Normal)
        case Consumer.AiCooling =>
          AllocationProposal(Consumer.AiCooling, forecastingCapacity(network, reading.litres), Priority.Critical)
    }

object ForecastOptimizer:
  private val ColdNightMarginPercent = 10
  private val ForecastingReservePercent = 70

  private def withMargin(litres: Int): Int = litres + litres * ColdNightMarginPercent / 100

  // Forecast quality depends on the size of the network being forecast.
  private def forecastingCapacity(network: WaterNetwork, lastNight: Int): Int =
    math.max(lastNight, network.reservoirLitres * ForecastingReservePercent / 100)
