package ch03

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new ParityBank).doSim { dut =>
    SimTimeout(50000)
    for (x <- 0 until 256) {
      val words = Array(x, x ^ 1, 0xff - x, 0x80)
      for (i <- words.indices) dut.io.words(i) #= words(i)
      sleep(1)
      val mask = words.indices.map { i =>
        (Integer.bitCount(words(i)) & 1) << i
      }.sum
      assert(dut.io.odd.toInt == mask, s"x=$x expected=$mask")
    }
  }
  println("[PASS] ParityBank")
}
