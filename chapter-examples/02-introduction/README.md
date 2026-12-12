# 02　简介

用两个条件输入控制 8 位计数器及其零值标志。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Introduction](../../source/SpinalHDL/Introduction/index.rst) · [A simple example](../../source/SpinalHDL/Introduction/A%20simple%20example.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch02.Generate`，生成 `hw/gen/FlagCounter.v` 和 `hw/gen/FlagCounter.vhd`。
- `sbt test` 执行 `ch02.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] FlagCounter`。也可用 `sbt "runMain ch02.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch02/FlagCounter.scala)，再对照 [自检仿真](hw/spinal/ch02/Check.scala)。

与原文的 `MyTopLevel` 一样，`cond0` 只使能计数，`cond1` 只强制拉高标志。复位后 `state = 0`，所以即使 `cond1 = 0`，`flag` 也为 1。

自检送入 320 拍，其中每 5 拍暂停一次，恰好递增 256 次。第 256 次递增后计数器回到零，标志再次拉高。

## 动手试试

将计数器改为 4 位，同时修改端口和参考模型的掩码，观察回绕周期。
