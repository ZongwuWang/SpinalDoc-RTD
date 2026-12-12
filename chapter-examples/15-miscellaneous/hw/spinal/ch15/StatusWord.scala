package ch15

import spinal.core._

class StatusFields extends Component {
  val io = new Bundle {
    val code = in UInt(3 bits)
    val events = in Bits(4 bits)
    val packed = out Bits(8 bits)
  }
  // 先创建被引用的信号，再计算摘要。每一位都只有一个驱动源。
  val anyEvent = io.events.orR
  io.packed(7) := anyEvent
  io.packed(6 downto 4) := io.code.asBits
  io.packed(3 downto 0) := io.events
}

class StatusWord extends Component {
  val io = new Bundle {
    val code = in UInt(3 bits)
    val events = in Bits(4 bits)
    val capture = in Bool()
    val snapshot = out Bits(8 bits)
  }
  val fields = new StatusFields
  fields.io.code := io.code
  fields.io.events := io.events
  // 只使用子组件的输出，不直接读取 fields.anyEvent。
  val saved = Reg(Bits(8 bits)) init 0
  when(io.capture) { saved := fields.io.packed }
  io.snapshot := saved
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new StatusWord)
  config.generateVhdl(new StatusWord)
}
