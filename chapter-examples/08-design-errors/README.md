# 08　设计错误

复现位宽不匹配，再验证显式截断与溢出提示。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Design errors](../../source/SpinalHDL/Design%20errors/index.rst) · [width_mismatch](../../source/SpinalHDL/Design%20errors/width_mismatch.rst) · [latch_detected](../../source/SpinalHDL/Design%20errors/latch_detected.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch08.Generate`，生成 `hw/gen/SafeNarrow.v` 和 `hw/gen/SafeNarrow.vhd`。
- `sbt test` 执行 `ch08.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] SafeNarrow`。也可用 `sbt "runMain ch08.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch08/SafeNarrow.scala)，再对照 [自检仿真](hw/spinal/ch08/Check.scala)。

`resize(4)` 明确保留低四位。使能时输入 `0xAB` 会输出 `0xB`，高四位非零使 `overflow` 置位。禁用时两个输出都为零。`y` 在条件外有默认值，所有路径都被赋值。自检覆盖 512 种组合。

## 单独复现诊断

[故障版本](hw/spinal/ch08/Broken.scala) 可以编译为 Scala 字节码，但在 SpinalHDL 检查硬件时失败。下面两条命令需要分别执行，预期退出码非零。

```sh
sbt "runMain ch08.BadWidth"
sbt "runMain ch08.BadLatch"
```

第一条查找 `WIDTH MISMATCH`，原因是把 8 位直接赋给 4 位。第二条查找 `LATCH DETECTED`，原因是禁用路径未驱动组合输出。对照 `SafeNarrow` 的两处修复，再运行默认命令。

## 动手试试

比较输入 15 和 16 时的输出，再把截断改为饱和输出 15，并修改参考模型。
