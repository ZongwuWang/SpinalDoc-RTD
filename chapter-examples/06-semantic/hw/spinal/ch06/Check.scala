package ch06

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new PriorityAlu).doSim { dut =>
    SimTimeout(50000)
    for {
      a <- 0 to 15
      b <- 0 to 15
      (op, answer) <- Seq(Action.Pass -> a, Action.Add -> (a + b),
                          Action.Xor -> (a ^ b), Action.Larger -> a.max(b))
      clear <- Seq(false, true)
    } {
      dut.io.a #= a
      dut.io.b #= b
      dut.io.op #= op
      dut.io.clear #= clear
      sleep(1)
      val expected = if (clear) 0 else answer
      assert(dut.io.result.toInt == expected, s"$a $b $op clear=$clear")
    }
  }
  println("[PASS] PriorityAlu")
}
