# 15　杂项

用明确的端口方向和位区间拼装状态字，避开常见层次错误。

对应原文（放在 SpinalDoc-RTD 内时可用）　[miscelenea](../../source/SpinalHDL/miscelenea/index.rst) · [frequent_errors](../../source/SpinalHDL/miscelenea/frequent_errors.rst) · [core/core_components](../../source/SpinalHDL/miscelenea/core/core_components.rst) · [core/elements](../../source/SpinalHDL/miscelenea/core/elements.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch15.Generate`，生成 `hw/gen/StatusWord.v` 和 `hw/gen/StatusWord.vhd`。
- `sbt test` 执行 `ch15.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] StatusWord`。也可用 `sbt "runMain ch15.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch15/StatusWord.scala)，再对照 [自检仿真](hw/spinal/ch15/Check.scala)。

子组件先定义 `anyEvent`，再把它写入最高位。`6 downto 4` 包含两个端点，正好容纳三位状态码。低四位存放事件。父组件只驱动子组件的输入，通过输出读取组合结果。

例如 `code = 3` 且 `events = 5` 时，抓拍得到 `0xB5`。测试枚举 128 种字段组合，每次抓拍后改变输入、撤销 `capture`，确认快照保持。

## 动手试试

增加一个单独的摘要输出端口，比较它和寄存后的 `snapshot(7)`，解释撤销抓拍时两者可能不同的原因。
