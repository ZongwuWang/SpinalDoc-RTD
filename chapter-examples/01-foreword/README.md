# 01　前言

对照组合逻辑、无复位寄存器和带复位寄存器。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Foreword](../../source/SpinalHDL/Foreword/index.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch01.Generate`，生成 `hw/gen/RegisterKinds.v` 和 `hw/gen/RegisterKinds.vhd`。
- `sbt test` 执行 `ch01.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] RegisterKinds`。也可用 `sbt "runMain ch01.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch01/RegisterKinds.scala)，再对照 [自检仿真](hw/spinal/ch01/Check.scala)。

把 `cond` 从 0 改为 1，时钟沿到来前只有 `immediate` 变化。上升沿之后，`delayed` 记录输入，`count` 加一。4 位计数器从 15 回到 0。

仿真先送一个低电平并等待采样，再读取没有复位值的 `delayed`。打开生成的 Verilog，找出哪个寄存器的更新依赖复位信号。

## 动手试试

给 `RegNext` 增加 `init False`，重新生成 RTL，比较复位分支。
