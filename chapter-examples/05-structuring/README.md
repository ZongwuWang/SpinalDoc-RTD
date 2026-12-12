# 05　结构化设计

用参数、子组件和 Area 组织双通道限幅器。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Structuring](../../source/SpinalHDL/Structuring/index.rst) · [components_hierarchy](../../source/SpinalHDL/Structuring/components_hierarchy.rst) · [area](../../source/SpinalHDL/Structuring/area.rst) · [function](../../source/SpinalHDL/Structuring/function.rst) · [parametrization](../../source/SpinalHDL/Structuring/parametrization.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch05.Generate`，生成 `hw/gen/DualLimiter.v` 和 `hw/gen/DualLimiter.vhd`。
- `sbt test` 执行 `ch05.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] DualLimiter`。也可用 `sbt "runMain ch05.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch05/DualLimiter.scala)，再对照 [自检仿真](hw/spinal/ch05/Check.scala)。

`LimitConfig` 在 Scala 构造期检查阈值是否能用指定宽度表示。函数 `channel` 从输入推导宽度并实例化 `Limiter`，每次调用都会创建独立硬件。`Area` 组织两路连接，不额外生成一级模块。

左路阈值 63，右路阈值 191。恰好等于阈值时保持原值且不报警。输入 (64, 191) 时输出 (63, 191)，`alarm` 为 1。测试覆盖 8 × 8 组边界组合。

## 动手试试

将一个阈值改为 256，运行 `sbt run`，定位构造期检查，再改回合法值。
