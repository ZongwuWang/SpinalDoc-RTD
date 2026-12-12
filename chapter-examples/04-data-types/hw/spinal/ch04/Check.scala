package ch04

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new SampleDecoder).doSim { dut =>
    SimTimeout(50000)
    val bias = Array(0, 1, -2, 3)
    for (word <- 0 until 256) {
      dut.io.raw #= word
      sleep(1)
      val channel = (word >> 5) & 3
      val delta = (word & 15) - (word & 16)
      assert(dut.io.sample.valid.toBoolean == (word >= 128))
      assert(dut.io.sample.channel.toInt == channel)
      assert(dut.io.sample.delta.toInt == delta)
      assert(dut.io.adjusted.toInt == delta + bias(channel))
      assert(dut.io.matches.toBoolean == ((word & 0x90) == 0x80))
    }
  }
  println("[PASS] SampleDecoder")
}
