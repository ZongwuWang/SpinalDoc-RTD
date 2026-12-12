# 12　形式验证

验证带使能的饱和计数器始终处于 2 到 10 之间。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Formal verification](../../source/SpinalHDL/Formal%20verification/index.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch12.Generate`，生成 `hw/gen/LimitedCounter.v` 和 `hw/gen/LimitedCounter.vhd`。
- `sbt test` 执行 `ch12.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] LimitedCounter`。也可用 `sbt "runMain ch12.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch12/LimitedCounter.scala)，再对照 [自检仿真](hw/spinal/ch12/Check.scala)。

复位值为 2。`inc` 为真且当前值小于 10 时递增，其余情况保持。仿真检查一条有暂停、递增和饱和的 30 拍轨迹。

`GenerationFlags.formal` 隔离验证逻辑。`assumeInitial` 约束起始复位，`pastValid` 避免在没有历史时读取上一拍。除上下界外，还检查暂停或到顶时保持，以及正常递增。

## 运行 15 步有界检查

为便于按时钟步建模，`EmitFormal` 使用同步复位，普通生成入口沿用默认异步复位。检查针对时钟沿上的状态转移，不覆盖异步复位的沿间行为。已用 YoWASP Yosys 0.71 验证，脚本中的 `async2sync` 用于转换边沿触发的检查单元。

[Formal.scala](hw/spinal/ch12/Formal.scala) 有独立的形式验证入口。先生成带断言的 SystemVerilog，再用 Yosys 的 SAT 后端运行 [check.ys](check.ys)。需要支持 `chformal -lower` 的 Yosys，或用 `python3 -m pip install yowasp-yosys` 安装 WebAssembly 版本。

```sh
sbt "runMain ch12.EmitFormal"
yosys -s check.ys
```

若使用 YoWASP，把最后一条命令换成 `YOWASP_MOUNT=/=. yowasp-yosys -s check.ys`（在 POSIX shell 下仅挂载当前工程）。看到 `SUCCESS` 表示在指定复位假设下，15 步内所有使能序列都没有触发断言。这是有界结论，不能推出任意深度都成立。

也可在安装好 SymbiYosys 和相应求解器后，按原文使用 `sbt "runMain ch12.Bmc"`。普通 `sbt test` 只调用 Verilator。

## 动手试试

把 `value < 10` 改为 `value <= 10`，重新生成形式验证文件并执行检查，观察到达 11 的反例。
