package ch07

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new SampleStore).doSim { dut =>
    SimTimeout(50000)
    dut.io.addr #= 0
    dut.io.data #= 0
    dut.io.write #= false
    dut.io.read #= false
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    val model = Array.fill(16)(0)
    def step(addr: Int, write: Boolean, read: Boolean, data: Int = 0): Unit = {
      dut.io.addr #= addr
      dut.io.data #= data
      dut.io.write #= write
      dut.io.read #= read
      dut.clockDomain.waitSampling()
      sleep(1)
      assert(dut.io.valid.toBoolean == (read && !write))
      if (write) model(addr) = data
      else if (read) assert(dut.io.q.toInt == model(addr), s"address=$addr")
    }
    for (i <- model.indices) step(i, true, false, i * 17)
    for (i <- model.indices.reverse) step(i, false, true)
    step(7, true, true, 0x5a)
    step(7, false, false)
    step(7, false, true)
  }
  println("[PASS] SampleStore")
}
