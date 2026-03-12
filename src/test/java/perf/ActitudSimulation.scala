package perf

import com.intuit.karate.gatling.PreDef._
import io.gatling.core.Predef._
import scala.concurrent.duration._

class ActitudSimulation extends Simulation {

  val protocol = karateProtocol()

  val actitudScenario = scenario("Actitud Load Test")
    .exec(karateFeature("classpath:features/actitud-load.feature"))

  setUp(
    actitudScenario.inject(
      rampUsers(10).during(10.seconds)
    )
  ).protocols(protocol)
   .assertions(
     global.responseTime.percentile(95).lt(25000),
     global.failedRequests.percent.lt(5)
   )
}
