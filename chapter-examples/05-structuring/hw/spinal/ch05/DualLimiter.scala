package ch05

import spinal.core._

case class LimitConfig(width: Int, limit: Int) {
  require(width > 0 && limit >= 0 && BigInt(limit) < (BigInt(1) << width))
}

class Limiter(cfg: LimitConfig) extends Component {
  val io = new Bundle {
    val x = in UInt(cfg.width bits)
    val y = out UInt(cfg.width bits)
    val clipped = out Bool()
  }
  io.clipped := io.x > cfg.limit
  io.y := Mux(io.clipped, U(cfg.limit, cfg.width bits), io.x)
}

class DualLimiter extends Component {
  val io = new Bundle {
    val left, right = in UInt(8 bits)
    val a, b = out UInt(8 bits)
    val alarm = out Bool()
  }

  def channel(x: UInt, limit: Int): Limiter = {
    val unit = new Limiter(LimitConfig(widthOf(x), limit))
    unit.io.x := x
    unit
  }
  val channels = new Area {
    val low = channel(io.left, 63)
    val high = channel(io.right, 191)
    io.a := low.io.y
    io.b := high.io.y
    io.alarm := low.io.clipped || high.io.clipped
  }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new DualLimiter)
  config.generateVhdl(new DualLimiter)
}
