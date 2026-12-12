# 06　赋值语义

观察默认赋值、分支选择和高优先级覆盖。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Semantic](../../source/SpinalHDL/Semantic/index.rst) · [assignments](../../source/SpinalHDL/Semantic/assignments.rst) · [when_switch](../../source/SpinalHDL/Semantic/when_switch.rst) · [rules](../../source/SpinalHDL/Semantic/rules.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch06.Generate`，生成 `hw/gen/PriorityAlu.v` 和 `hw/gen/PriorityAlu.vhd`。
- `sbt test` 执行 `ch06.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] PriorityAlu`。也可用 `sbt "runMain ch06.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch06/PriorityAlu.scala)，再对照 [自检仿真](hw/spinal/ch06/Check.scala)。

默认输出 `a`，因此 `Pass` 不需要单独的分支。`switch` 负责加法、异或、取大，`Mux` 在两个操作数之间选择。`+^` 保留进位，所以 15 + 15 得 30。

最后的 `when(clear)` 优先级最高。仿真遍历 16 × 16 × 4 × 2 种输入，包含加法和清零同时有效的情况。

## 动手试试

把清零条件挪到默认赋值之后、`switch` 之前，运行仿真，找出哪种操作先暴露优先级变化。
