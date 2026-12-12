package ch11

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.withWave.compile(new PipelinedMath).doSim { dut =>
    SimTimeout(50000)
    dut.io.valid #= false
    dut.io.a #= 0
    dut.io.b #= 0
    dut.io.c #= 0
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    val rng = new scala.util.Random(2026)
    val vectors = Vector.tabulate(100) { i =>
      (rng.nextInt(256), rng.nextInt(256), rng.nextInt(256), i % 4 != 0)
    }
    val idle = (0, 0, 0, false)

    val driver = fork {
      for ((a, b, c, valid) <- vectors :+ idle) {
        dut.clockDomain.waitFallingEdge()
        dut.io.a #= a
        dut.io.b #= b
        dut.io.c #= c
        dut.io.valid #= valid
      }
    }
    val monitor = fork {
      var checked = 0
      for ((a, b, c, valid) <- idle +: vectors) {
        dut.clockDomain.waitSampling()
        sleep(1)
        assert(dut.io.done.toBoolean == valid)
        if (valid) {
          val expected = (a + b - c) & 0xff
          assert(dut.io.result.toInt == expected, s"inputs=($a,$b,$c)")
          checked += 1
        }
      }
      assert(checked == 75)
    }
    driver.join()
    monitor.join()
  }
  println("[PASS] PipelinedMath")
}
