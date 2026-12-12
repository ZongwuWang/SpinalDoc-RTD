package ch07

import spinal.core._

class SampleStore extends Component {
  val io = new Bundle {
    val addr = in UInt(4 bits)
    val data = in Bits(8 bits)
    val write, read = in Bool()
    val q = out Bits(8 bits)
    val valid = out Bool()
  }

  val ram = Mem(Bits(8 bits), 16)
  when(io.write) { ram.write(io.addr, io.data) }
  // 同地址读写时选择写，不依赖特定器件的 RAM 冲突语义。
  val acceptRead = io.read && !io.write
  io.q := ram.readSync(io.addr, acceptRead)
  io.valid := RegNext(acceptRead) init False
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new SampleStore)
  config.generateVhdl(new SampleStore)
}
