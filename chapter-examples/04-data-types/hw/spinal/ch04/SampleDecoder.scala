package ch04

import spinal.core._

case class Sample() extends Bundle {
  val valid = Bool()
  val channel = UInt(2 bits)
  val delta = SInt(5 bits)
}

class SampleDecoder extends Component {
  val io = new Bundle {
    val raw = in Bits(8 bits)
    val sample = out(Sample())
    val adjusted = out SInt(6 bits)
    val matches = out Bool()
  }

  val biases = Vec(Seq(0, 1, -2, 3).map(value => S(value, 6 bits)))
  io.sample.valid := io.raw(7)
  io.sample.channel := io.raw(6 downto 5).asUInt
  io.sample.delta := io.raw(4 downto 0).asSInt
  io.adjusted := io.sample.delta.resize(6) + biases(io.sample.channel)
  io.matches := io.raw === M"1--0----"
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new SampleDecoder)
  config.generateVhdl(new SampleDecoder)
}
