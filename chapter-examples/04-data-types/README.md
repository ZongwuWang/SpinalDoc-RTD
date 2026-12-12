# 04　数据类型

将打包字节解码为通道号、标志和有符号样本。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Data types](../../source/SpinalHDL/Data%20types/index.rst) · [bool](../../source/SpinalHDL/Data%20types/bool.rst) · [bits](../../source/SpinalHDL/Data%20types/bits.rst) · [Int](../../source/SpinalHDL/Data%20types/Int.rst) · [bundle](../../source/SpinalHDL/Data%20types/bundle.rst) · [Vec](../../source/SpinalHDL/Data%20types/Vec.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch04.Generate`，生成 `hw/gen/SampleDecoder.v` 和 `hw/gen/SampleDecoder.vhd`。
- `sbt test` 执行 `ch04.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] SampleDecoder`。也可用 `sbt "runMain ch04.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch04/SampleDecoder.scala)，再对照 [自检仿真](hw/spinal/ch04/Check.scala)。

| 位段 | 类型 | 含义 |
| --- | --- | --- |
| 7 | `Bool` | 有效位 |
| 6..5 | `UInt` | 在 `Vec` 里选择偏置 0、1、−2、3 |
| 4..0 | `SInt` | 五位补码，范围 −16 到 15 |

输入 `0xDF` 表示有效、通道 2、样本 −1，符号扩展后加偏置得到 −3。掩码 `1--0----` 只匹配有效且非负的样本。即使有效位为 0，组合电路也计算数值。仿真逐一检查全部 256 个字节。

## 动手试试

把通道 2 的偏置改为 −5，同步调整仿真参考表，查看最小输出值。
