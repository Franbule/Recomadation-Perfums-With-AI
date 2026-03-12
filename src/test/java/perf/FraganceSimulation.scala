package perf

import com.intuit.karate.gatling.PreDef._
import io.gatling.core.Predef._
import scala.concurrent.duration._

class FraganceSimulation extends Simulation {

  val protocol = karateProtocol()

  val fraganceScenario = scenario("Fragance Load Test")
    .exec(karateFeature("classpath:features/fragance-load.feature"))

  setUp(
    fraganceScenario.inject(
      rampUsers(10).during(10.seconds)
    )
  ).protocols(protocol)
   .assertions(
     global.responseTime.percentile(95).lt(120000),
     global.failedRequests.percent.lt(10)
   )
}
