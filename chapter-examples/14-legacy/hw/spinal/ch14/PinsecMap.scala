package ch14

import spinal.core._

class PinsecMap extends Component {
  val io = new Bundle {
    val address = in UInt(32 bits)
    val ram, sdram, apb = out Bool()
    val select = out Bits(6 bits)
    val offset = out UInt(12 bits)
  }

  io.ram := io.address(31 downto 12) === 0
  io.sdram := io.address(31 downto 26) === 0x10
  io.apb := io.address(31 downto 20) === 0xf00
  io.offset := io.address(11 downto 0)

  // 从低到高依次表示 GPIO A、GPIO B、UART、定时器、VGA、调试口。
  val pages = Seq(0x00, 0x01, 0x10, 0x20, 0x30, 0xf0)
  for ((page, index) <- pages.zipWithIndex) {
    io.select(index) := io.apb && io.address(19 downto 12) === page
  }
}

object Generate extends App {
  val config = SpinalConfig(targetDirectory = "hw/gen")
  config.generateVerilog(new PinsecMap)
  config.generateVhdl(new PinsecMap)
}
