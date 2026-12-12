package ch02

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new FlagCounter).doSim { dut =>
    SimTimeout(50000)
    dut.io.cond0 #= false
    dut.io.cond1 #= false
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    sleep(1)
    assert(dut.io.state.toInt == 0 && dut.io.flag.toBoolean)

    var model = 0
    for (i <- 0 until 320) {
      val enable = i % 5 != 0
      val force = i % 7 == 0
      dut.io.cond0 #= enable
      dut.io.cond1 #= force
      dut.clockDomain.waitSampling()
      sleep(1)
      if (enable) model = (model + 1) & 0xff
      assert(dut.io.state.toInt == model, s"cycle=$i")
      assert(dut.io.flag.toBoolean == (model == 0 || force))
    }
    assert(model == 0)
  }
  println("[PASS] FlagCounter")
}
