package ch09

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new PacketGuard).doSim { dut =>
    SimTimeout(50000)
    dut.io.tag #= 0
    dut.io.data #= 0
    dut.io.valid #= false
    dut.io.ready #= false
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    for (word <- Seq(0xa35, 0x001, 0xff0)) {
      dut.io.tag #= word >> 8
      dut.io.data #= word & 0xff
      dut.io.valid #= true
      for (ready <- Seq(false, false, true)) {
        dut.io.ready #= ready
        sleep(1)
        assert(dut.io.packet.toInt == word)
        assert(dut.io.fire.toBoolean == ready)
        dut.clockDomain.waitSampling()
        sleep(1)
      }
    }
    dut.io.valid #= false
    dut.clockDomain.waitSampling()
    sleep(1)
    assert(!dut.io.fire.toBoolean)
  }
  println("[PASS] PacketGuard")
}
