package ch09

import spinal.core._

class PacketGuard extends Component {
  val io = new Bundle {
    val tag = in Bits(4 bits)
    val data = in Bits(8 bits)
    val valid, ready = in Bool()
    val packet = out Bits(12 bits)
    val fire = out Bool()
  }

  io.packet := Cat(io.tag, io.data)
  io.fire := io.valid && io.ready
  require(widthOf(io.packet) == widthOf(io.tag) + widthOf(io.data))

  val stalled = RegNext(io.valid && !io.ready) init False
  val previous = RegNext(io.packet)
  when(stalled) {
    assert(io.valid && io.packet === previous, "packet changed while stalled")
  }
  when(io.fire) { report(L"accepted packet=${io.packet}") }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new PacketGuard)
  config.generateVhdl(new PacketGuard)
}
