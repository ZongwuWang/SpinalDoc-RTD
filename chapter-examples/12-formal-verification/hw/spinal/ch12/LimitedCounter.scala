package ch12

import spinal.core._

class LimitedCounter extends Component {
  val io = new Bundle {
    val inc = in Bool()
    val count = out UInt(4 bits)
  }

  val value = Reg(UInt(4 bits)) init 2
  when(io.inc && value < 10) { value := value + 1 }
  io.count := value

  GenerationFlags.formal {
    import spinal.core.formal._
    assumeInitial(ClockDomain.current.isResetActive)
    assert(value >= 2 && value <= 10)
    when(pastValid() && !past(ClockDomain.current.isResetActive)) {
      when(past(value) === 10 || !past(io.inc)) {
        assert(value === past(value))
      } otherwise {
        assert(value === past(value) + 1)
      }
    }
  }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new LimitedCounter)
  config.generateVhdl(new LimitedCounter)
}
