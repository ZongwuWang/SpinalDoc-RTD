package ch02

import spinal.core._

class FlagCounter extends Component {
  val io = new Bundle {
    val cond0, cond1 = in Bool()
    val state = out UInt(8 bits)
    val flag = out Bool()
  }

  val counter = Reg(UInt(8 bits)) init 0
  when(io.cond0) { counter := counter + 1 }
  io.state := counter
  io.flag := (counter === 0) || io.cond1
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new FlagCounter)
  config.generateVhdl(new FlagCounter)
}
