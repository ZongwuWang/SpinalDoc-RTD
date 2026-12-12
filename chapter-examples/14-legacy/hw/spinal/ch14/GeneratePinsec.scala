package ch14

import spinal.core._
import spinal.lib.soc.pinsec.Pinsec

object GeneratePinsec extends App {
  SpinalConfig(targetDirectory = "hw/gen/pinsec").generateVerilog(new Pinsec(100 MHz))
}
