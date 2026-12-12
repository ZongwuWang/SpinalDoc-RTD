package ch13

import spinal.core._

// 每个串行位持续 clocksPerBit 个系统时钟。
class BitTimer(clocksPerBit: Int) extends Component {
  require(clocksPerBit >= 2)
  val enable = in Bool()
  val tick = out Bool()
  val phase = Reg(UInt(log2Up(clocksPerBit) bits)) init 0
  tick := enable && phase === clocksPerBit - 1
  when(!enable || tick) { phase := 0 } otherwise { phase := phase + 1 }
}

class GraySerial(clocksPerBit: Int = 4) extends Component {
  val io = new Bundle {
    val r, g, b = in UInt(8 bits)
    val valid = in Bool()
    val ready, tx = out Bool()
  }

  // 近似亮度 (R + 2G + B) / 4。10 位足够容纳 1020。
  val total = io.r.resize(10) + (io.g << 1).resize(10) + io.b.resize(10)
  val gray = total(9 downto 2)
  val frame = Reg(Bits(10 bits)) init B"10'x3ff"
  val remaining = Reg(UInt(4 bits)) init 0
  val timer = new BitTimer(clocksPerBit)
  timer.enable := remaining =/= 0
  io.ready := remaining === 0
  io.tx := frame(0)

  when(io.valid && io.ready) {
    // 停止位在最高位，最低的起始位最先发出。
    frame := True ## gray.asBits ## False
    remaining := 10
  } elsewhen(timer.tick) {
    frame := True ## frame(9 downto 1)
    remaining := remaining - 1
  }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new GraySerial)
  config.generateVhdl(new GraySerial)
}
