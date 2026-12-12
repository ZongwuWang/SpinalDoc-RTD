package ch16

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new AdderTree).doSim { dut =>
    SimTimeout(50000)
    val inputs = Seq(0, 1, 127, 128, 255)
    for (a <- inputs; b <- inputs; c <- inputs; d <- inputs) {
      dut.io.a #= a
      dut.io.b #= b
      dut.io.c #= c
      dut.io.d #= d
      sleep(1)
      assert(dut.io.total.toInt == a + b + c + d, s"inputs=$a,$b,$c,$d")
    }
  }
  println("[PASS] AdderTree")
}
