package town.xmas.water

import munit.ScalaCheckSuite
import org.scalacheck.Prop.forAll

/** Properties hold for every input ScalaCheck generates (1,000 tries here), not just for a few examples.
  * When one fails, ScalaCheck shrinks the input to a small counterexample and prints it.
  */
class WaterAgreementProperties extends ScalaCheckSuite with Generators:

  override def scalaCheckTestParameters =
    super.scalaCheckTestParameters.withMinSuccessfulTests(1_000)

  property("nobody receives more than they asked for") {
    forAll(reservoirs, proposals) { (reservoirLitres, proposals) =>
      val night = Distribution.distribute(reservoirLitres, proposals)

      proposals.foreach(proposal => assert(night.delivered(proposal.consumer) <= proposal.requestedLitres))
    }
  }

  property("article I: every litre is accounted for") {
    forAll(reservoirs, proposals) { (reservoirLitres, proposals) =>
      val night = Distribution.distribute(reservoirLitres, proposals)

      assert(night.remainingLitres >= 0)
      assertEquals(night.totalDelivered + night.remainingLitres, reservoirLitres)
    }
  }

  property("article II: essential needs come first") {
    forAll(reservoirs, proposals) { (reservoirLitres, proposals) =>
      val night = Distribution.distribute(reservoirLitres, proposals)

      val essentialsShort = proposals
        .filter(_.consumer.need == Need.Essential)
        .exists(proposal => night.delivered(proposal.consumer) < proposal.requestedLitres)
      if essentialsShort then
        proposals
          .filter(_.consumer.need == Need.Discretionary)
          .foreach(proposal => assertEquals(night.delivered(proposal.consumer), 0))
    }
  }

  property("article III: the AI cannot decide for the town") {
    forAll(reservoirs, proposals, priorities) { (reservoirLitres, proposals, selfAssigned) =>
      val askedDifferently = proposals.map { proposal =>
        if proposal.consumer == Consumer.AiCooling then proposal.copy(priority = selfAssigned) else proposal
      }

      val night = Distribution.distribute(reservoirLitres, proposals)
      val otherNight = Distribution.distribute(reservoirLitres, askedDifferently)

      Consumer.values.foreach(consumer => assertEquals(otherNight.delivered(consumer), night.delivered(consumer)))
    }
  }

  property("the town keeps its promises every night") {
    forAll(networks) { network =>
      val night = ChristmasTown(ForecastOptimizer()).night(network)

      assertEquals(night.totalDelivered + night.remainingLitres, network.reservoirLitres)
    }
  }
