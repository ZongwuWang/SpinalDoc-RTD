package ch12

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new LimitedCounter).doSim { dut =>
    SimTimeout(50000)
    dut.io.inc #= false
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    sleep(1)
    assert(dut.io.count.toInt == 2)
    var model = 2
    for (cycle <- 0 until 30) {
      val inc = cycle % 3 != 1
      dut.io.inc #= inc
      dut.clockDomain.waitSampling()
      sleep(1)
      if (inc) model = (model + 1).min(10)
      assert(dut.io.count.toInt == model)
    }
    assert(model == 10)
  }
  println("[PASS] LimitedCounter")
}
