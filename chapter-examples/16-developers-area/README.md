# 16　开发者专区

编写只读编译阶段，遍历网表并统计加法表达式。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Developers area](../../source/SpinalHDL/Developers%20area/index.rst) · [spinalhdl_datamodel](../../source/SpinalHDL/Developers%20area/spinalhdl_datamodel.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch16.Generate`，生成 `hw/gen/AdderTree.v` 和 `hw/gen/AdderTree.vhd`。
- `sbt test` 执行 `ch16.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] AdderTree`。也可用 `sbt "runMain ch16.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch16/AdderTree.scala)，再对照 [自检仿真](hw/spinal/ch16/Check.scala)。

`AdderTree` 的两组 8 位输入先两两相加，各产生 9 位中间值，第二层再相加得到 10 位。四路全为 255 时应输出 1020。

`CountAdders` 通过 `addTransformationPhase` 注册。`walkExpression` 递归查找加法节点，`hasNetlistImpact = false` 表明该阶段只读。运行 `sbt run` 时，两种 RTL 各展开一次，各应打印 `[netlist] adders=3`。这是展开阶段的表达式数量，综合器仍可优化逻辑。

`sbt test` 独立验证 625 种输入的数值结果。这里使用了 `spinal.core.internals`，升级库版本时请一并检查阶段接口。

## 动手试试

改用一条串行加法链，保留每级进位并调整输出宽度。比较加法数量和逻辑深度。
