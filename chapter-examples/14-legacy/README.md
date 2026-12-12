# 14　历史设计

复现旧版 Pinsec 的地址映射，定位 RAM、SDRAM 和 APB 外设。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Legacy](../../source/SpinalHDL/Legacy/index.rst) · [riscv](../../source/SpinalHDL/Legacy/riscv.rst) · [pinsec/hardware](../../source/SpinalHDL/Legacy/pinsec/hardware.rst) · [pinsec/hardware_toplevel](../../source/SpinalHDL/Legacy/pinsec/hardware_toplevel.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch14.Generate`，生成 `hw/gen/PinsecMap.v` 和 `hw/gen/PinsecMap.vhd`。
- `sbt test` 执行 `ch14.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] PinsecMap`。也可用 `sbt "runMain ch14.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch14/PinsecMap.scala)，再对照 [自检仿真](hw/spinal/ch14/Check.scala)。

本例抽取早期 RISC-V SoC 的两级地址译码。片内 RAM 从 `0x00000000` 开始，占 4 KiB。SDRAM 从 `0x40000000` 开始，占 64 MiB。APB 窗口从 `0xF0000000` 开始，占 1 MiB。

| `select` 位 | 外设 | 起始地址 |
| --- | --- | --- |
| 0 | GPIO A | `0xF0000000` |
| 1 | GPIO B | `0xF0001000` |
| 2 | UART | `0xF0010000` |
| 3 | Timer | `0xF0020000` |
| 4 | VGA | `0xF0030000` |
| 5 | Debug | `0xF00F0000` |

每个外设占 4 KiB。访问 `0xF0010014` 时，`select = 4`，`offset = 0x014`。窗口内没有映射的页仍命中 `apb`，所有外设选择位均为零。仿真检查各窗口边界和全部 256 页的首尾地址。

## 展开完整的历史 SoC

[GeneratePinsec.scala](hw/spinal/ch14/GeneratePinsec.scala) 直接使用库中的 Pinsec，执行 `sbt "runMain ch14.GeneratePinsec"` 可在 `hw/gen/pinsec/` 查看完整 Verilog。默认自检只验证地址映射，不涉及 CPU 启动或运行固件。

## 动手试试

增加一个 4 KiB 外设，扩展 `select`，并在参考地址表里添加相应起始偏移。
