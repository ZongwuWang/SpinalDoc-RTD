package ch08

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new SafeNarrow).doSim { dut =>
    SimTimeout(50000)
    for (x <- 0 to 255; enabled <- Seq(false, true)) {
      dut.io.x #= x
      dut.io.enable #= enabled
      sleep(1)
      assert(dut.io.y.toInt == (if (enabled) x & 15 else 0))
      assert(dut.io.overflow.toBoolean == (enabled && x > 15))
    }
  }
  println("[PASS] SafeNarrow")
}
