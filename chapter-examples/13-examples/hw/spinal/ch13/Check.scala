package ch13

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new GraySerial).doSim { dut =>
    SimTimeout(50000)
    dut.io.valid #= false
    dut.io.r #= 0
    dut.io.g #= 0
    dut.io.b #= 0
    dut.clockDomain.forkStimulus(10)
    def step(): Unit = {
      dut.clockDomain.waitSampling()
      sleep(1)
    }
    step()
    for ((r, g, b) <- Seq((0, 0, 0), (255, 255, 255), (255, 0, 0),
                          (0, 255, 0), (21, 87, 160))) {
      assert(dut.io.ready.toBoolean && dut.io.tx.toBoolean)
      dut.io.r #= r
      dut.io.g #= g
      dut.io.b #= b
      dut.io.valid #= true
      step()
      dut.io.valid #= false
      dut.io.r #= 0
      dut.io.g #= 0
      dut.io.b #= 0
      val gray = (r + 2 * g + b) / 4
      val frame = (1 << 9) | (gray << 1)
      for (bit <- 0 until 10; cycle <- 0 until 4) {
        assert(!dut.io.ready.toBoolean)
        assert(dut.io.tx.toBoolean == (((frame >> bit) & 1) != 0),
          s"gray=$gray bit=$bit cycle=$cycle")
        step()
      }
      assert(dut.io.ready.toBoolean && dut.io.tx.toBoolean)
    }
  }
  println("[PASS] GraySerial")
}
