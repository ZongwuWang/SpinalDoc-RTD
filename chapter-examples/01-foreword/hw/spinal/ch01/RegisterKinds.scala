package ch01

import spinal.core._

class RegisterKinds extends Component {
  val io = new Bundle {
    val cond = in Bool()
    val immediate, delayed = out Bool()
    val count = out UInt(4 bits)
  }

  // 组合信号随输入改变。没有 init 的寄存器只在采样后有确定结果。
  io.immediate := False
  when(io.cond) { io.immediate := True }
  io.delayed := RegNext(io.cond)

  val count = Reg(UInt(4 bits)) init 0
  when(io.cond) { count := count + 1 }
  io.count := count
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new RegisterKinds)
  config.generateVhdl(new RegisterKinds)
}
