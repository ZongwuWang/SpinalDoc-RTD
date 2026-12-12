package ch03

import spinal.core._

class ParityBank(lanes: Int = 4, width: Int = 8) extends Component {
  require(lanes > 0 && width > 0)
  val io = new Bundle {
    val words = in Vec(Bits(width bits), lanes)
    val odd = out Bits(lanes bits)
  }

  // Scala 在 elaboration 阶段展开循环，所有通道并行工作。
  for (i <- 0 until lanes) {
    io.odd(i) := io.words(i).xorR
  }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new ParityBank)
  config.generateVhdl(new ParityBank)
}
