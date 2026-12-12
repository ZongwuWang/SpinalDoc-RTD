package ch05

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new DualLimiter).doSim { dut =>
    SimTimeout(50000)
    val boundaries = Seq(0, 62, 63, 64, 190, 191, 192, 255)
    for (left <- boundaries; right <- boundaries) {
      dut.io.left #= left
      dut.io.right #= right
      sleep(1)
      assert(dut.io.a.toInt == left.min(63))
      assert(dut.io.b.toInt == right.min(191))
      assert(dut.io.alarm.toBoolean == (left > 63 || right > 191))
    }
  }
  println("[PASS] DualLimiter")
}
