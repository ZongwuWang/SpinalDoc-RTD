package ch10

import spinal.core._
import spinal.lib._

class BufferedStream extends Component {
  val io = new Bundle {
    val source = slave(Stream(Bits(8 bits)))
    val sink = master(Stream(Bits(8 bits)))
    val used = out UInt(3 bits)
  }

  val fifo = StreamFifo(Bits(8 bits), depth = 4)
  fifo.io.push << io.source
  io.sink << fifo.io.pop
  io.used := fifo.io.occupancy
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new BufferedStream)
  config.generateVhdl(new BufferedStream)
}
