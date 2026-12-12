# 09　其他语言特性

用 Cat 打包字段，用硬件断言检查背压期间的数据稳定性。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Other language features](../../source/SpinalHDL/Other%20language%20features/index.rst) · [utils](../../source/SpinalHDL/Other%20language%20features/utils.rst) · [assertion](../../source/SpinalHDL/Other%20language%20features/assertion.rst) · [report](../../source/SpinalHDL/Other%20language%20features/report.rst) · [vhdl_generation](../../source/SpinalHDL/Other%20language%20features/vhdl_generation.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch09.Generate`，生成 `hw/gen/PacketGuard.v` 和 `hw/gen/PacketGuard.vhd`。
- `sbt test` 执行 `ch09.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] PacketGuard`。也可用 `sbt "runMain ch09.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch09/PacketGuard.scala)，再对照 [自检仿真](hw/spinal/ch09/Check.scala)。

`Cat(tag, data)` 把标签放在高 4 位，例如 `0xA` 和 `0x35` 合成 `0xA35`。Scala 的 `require` 在生成电路时检查宽度，硬件 `assert` 在时钟沿检查上一拍未完成的传输。

每个包先等待两拍再握手。等待结束的那一拍仍要保持原包，下一拍才能切换。`report` 在握手时打印数据，测试独立检查拼接结果和 `fire`。

## 动手试试

让发送端在等待的第二拍改变数据，观察稳定性断言。若要单独观察 RTL 诊断，先相应调整仿真里对当前组合输出的检查。
