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
