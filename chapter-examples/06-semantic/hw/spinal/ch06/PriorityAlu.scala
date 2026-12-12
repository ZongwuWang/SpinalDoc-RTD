package ch06

import spinal.core._

object Action extends SpinalEnum {
  val Pass, Add, Xor, Larger = newElement()
}

class PriorityAlu extends Component {
  val io = new Bundle {
    val a, b = in UInt(4 bits)
    val op = in(Action())
    val clear = in Bool()
    val result = out UInt(5 bits)
  }

  io.result := io.a.resize(5)
  switch(io.op) {
    is(Action.Add)    { io.result := io.a +^ io.b }
    is(Action.Xor)    { io.result := (io.a ^ io.b).resize(5) }
    is(Action.Larger) { io.result := Mux(io.a > io.b, io.a, io.b).resize(5) }
  }
  // 最后的条件赋值在 clear 为真时覆盖前面的选择。
  when(io.clear) { io.result := 0 }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new PriorityAlu)
  config.generateVhdl(new PriorityAlu)
}
