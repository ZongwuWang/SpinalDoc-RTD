package ch08

import spinal.core._

// 仅在显式执行相应入口时展开错误设计。
object BadWidth extends App {
  SpinalConfig(targetDirectory = "hw/gen").generateVerilog(new Component {
    val x = in UInt(8 bits)
    val y = out UInt(4 bits)
    y := x
  })
}

object BadLatch extends App {
  SpinalConfig(targetDirectory = "hw/gen").generateVerilog(new Component {
    val enable = in Bool()
    val x = in UInt(4 bits)
    val y = out UInt(4 bits)
    when(enable) { y := x }
  })
}
