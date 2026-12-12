package ch16

import spinal.core._
import spinal.core.internals._

class AdderTree extends Component {
  val io = new Bundle {
    val a, b, c, d = in UInt(8 bits)
    val total = out UInt(10 bits)
  }

  val left = io.a +^ io.b
  val right = io.c +^ io.d
  io.total := left +^ right
}

class CountAdders extends Phase {
  override def hasNetlistImpact: Boolean = false

  override def impl(pc: PhaseContext): Unit = {
    var count = 0
    pc.walkExpression {
      case _: Operator.BitVector.Add => count += 1
      case _ =>
    }
    println(s"[netlist] adders=$count")
    require(count == 3, s"expected 3 adders, got $count")
  }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.addTransformationPhase(new CountAdders)
  config.generateVerilog(new AdderTree)
  config.generateVhdl(new AdderTree)
}
