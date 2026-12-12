package ch12

import spinal.core._
import spinal.core.formal._

object EmitFormal extends App {
  SpinalConfig(
    targetDirectory = "hw/gen",
    defaultConfigForClockDomains = ClockDomainConfig(resetKind = SYNC)
  ).includeFormal.generateSystemVerilog(new LimitedCounter)
}

object Bmc extends App {
  FormalConfig.withBMC(15).doVerify(new LimitedCounter)
}
