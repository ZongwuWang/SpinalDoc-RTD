package ch01

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new RegisterKinds).doSim { dut =>
    SimTimeout(50000)
    dut.io.cond #= false
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    sleep(1)
    var expected = 0
    var previous = false
    for (cond <- Seq(false, true, false) ++ Seq.fill(16)(true)) {
      dut.io.cond #= cond
      sleep(1)
      assert(dut.io.immediate.toBoolean == cond)
      assert(dut.io.delayed.toBoolean == previous)
      dut.clockDomain.waitSampling()
      sleep(1)
      previous = cond
      if (cond) expected = (expected + 1) & 15
      assert(dut.io.count.toInt == expected)
      assert(dut.io.delayed.toBoolean == cond)
    }
  }
  println("[PASS] RegisterKinds")
}
