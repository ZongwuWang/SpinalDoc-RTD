package ch14

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new PinsecMap).doSim { dut =>
    SimTimeout(50000)
    val base = 0xf0000000L
    val devices = Seq(0x00000L, 0x01000L, 0x10000L, 0x20000L, 0x30000L, 0xf0000L)
    val boundaries = Seq(0L, 4095L, 4096L, 0x3fffffffL, 0x40000000L,
                         0x43ffffffL, 0x44000000L, base - 1, base + 0x100000L,
                         0xffffffffL)
    val pages = for (page <- 0 until 256; offset <- Seq(0, 4095))
      yield base + page * 4096L + offset
    for (addr <- boundaries ++ pages) {
      dut.io.address #= addr
      sleep(1)
      val index = devices.indexWhere(start => addr >= base + start && addr < base + start + 4096)
      val mask = if (index < 0) 0 else 1 << index
      assert(dut.io.ram.toBoolean == (addr < 4096))
      assert(dut.io.sdram.toBoolean == (addr >= 0x40000000L && addr < 0x44000000L))
      assert(dut.io.apb.toBoolean == (addr >= base && addr < base + 0x100000L))
      assert(dut.io.select.toInt == mask, f"address=0x$addr%08x")
      assert(dut.io.offset.toInt == (addr & 0xfff))
    }
  }
  println("[PASS] PinsecMap")
}
