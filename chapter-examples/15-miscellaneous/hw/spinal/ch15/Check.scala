package ch15

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new StatusWord).doSim { dut =>
    SimTimeout(50000)
    dut.io.capture #= false
    dut.io.code #= 0
    dut.io.events #= 0
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    sleep(1)
    assert(dut.io.snapshot.toInt == 0)
    for (code <- 0 to 7; events <- 0 to 15) {
      val summary = if (events == 0) 0 else 0x80
      val expected = summary | (code << 4) | events
      for (capture <- Seq(true, false)) {
        dut.io.capture #= capture
        dut.io.code #= (if (capture) code else 7 - code)
        dut.io.events #= (if (capture) events else 15 - events)
        dut.clockDomain.waitSampling()
        sleep(1)
        assert(dut.io.snapshot.toInt == expected, s"capture=$capture expected=$expected")
      }
    }
  }
  println("[PASS] StatusWord")
}
