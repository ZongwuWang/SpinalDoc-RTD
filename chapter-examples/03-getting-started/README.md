# 03　快速入门

用 Scala 参数和循环生成多路奇偶校验电路。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Getting Started](../../source/SpinalHDL/Getting%20Started/index.rst) · [Install and setup](../../source/SpinalHDL/Getting%20Started/Install%20and%20setup.rst) · [SBT](../../source/SpinalHDL/Getting%20Started/SBT.rst) · [Scala Guide/interaction](../../source/SpinalHDL/Getting%20Started/Scala%20Guide/interaction.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch03.Generate`，生成 `hw/gen/ParityBank.v` 和 `hw/gen/ParityBank.vhd`。
- `sbt test` 执行 `ch03.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] ParityBank`。也可用 `sbt "runMain ch03.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch03/ParityBank.scala)，再对照 [自检仿真](hw/spinal/ch03/Check.scala)。

先执行 `sbt compile`，再看 `build.sbt` 中的源码路径、编译插件和默认入口。可以进入 `sbt` 交互模式依次输入 `run`、`test`、`exit`，省去重复启动的时间。

`lanes` 和 `width` 是构建时的 Scala 整数。每个 `xorR` 把一组输入归约成一位，1 表示该字含奇数个 1。输入依次为 `00 01 FF 80` 时，输出为二进制 `1010`，第 0 路放在最低位。自检穷举第 0 路的 256 种取值。

## 动手试试

把默认通道数改为 5，在测试的数组末尾补一个字节，再比较两次生成的 Verilog 端口。
