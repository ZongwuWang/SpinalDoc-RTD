package ch11

import spinal.core._

class PipelinedMath extends Component {
  val io = new Bundle {
    val a, b, c = in UInt(8 bits)
    val valid = in Bool()
    val result = out UInt(8 bits)
    val done = out Bool()
  }

  // 保留低八位。c 与第一级的加法结果必须属于同一笔事务。
  val sum = RegNext(io.a + io.b)
  val sub = RegNext(io.c)
  val active = RegNext(io.valid) init False
  io.result := RegNext(sum - sub)
  io.done := RegNext(active) init False
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new PipelinedMath)
  config.generateVhdl(new PipelinedMath)
}
