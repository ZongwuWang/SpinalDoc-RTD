package ch08

import spinal.core._

class SafeNarrow extends Component {
  val io = new Bundle {
    val x = in UInt(8 bits)
    val enable = in Bool()
    val y = out UInt(4 bits)
    val overflow = out Bool()
  }

  io.y := 0
  when(io.enable) { io.y := io.x.resize(4) }
  io.overflow := io.enable && io.x(7 downto 4).orR
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new SafeNarrow)
  config.generateVhdl(new SafeNarrow)
}
