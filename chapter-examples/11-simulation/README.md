# 11　仿真

用并行激励和监视线程验证两级流水线，保存波形。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Simulation](../../source/SpinalHDL/Simulation/index.rst) · [signal](../../source/SpinalHDL/Simulation/signal.rst) · [clock](../../source/SpinalHDL/Simulation/clock.rst) · [threadFull](../../source/SpinalHDL/Simulation/threadFull.rst) · [examples/synchronous](../../source/SpinalHDL/Simulation/examples/synchronous.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch11.Generate`，生成 `hw/gen/PipelinedMath.v` 和 `hw/gen/PipelinedMath.vhd`。
- `sbt test` 执行 `ch11.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] PipelinedMath`。也可用 `sbt "runMain ch11.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch11/PipelinedMath.scala)，再对照 [自检仿真](hw/spinal/ch11/Check.scala)。

第一个上升沿锁存 `a + b` 和 `c`，第二个上升沿得到 `(a + b − c) mod 256`。无效拍同样经过流水线，此时忽略结果。

`driver` 在下降沿送数据，`monitor` 在上升沿后等待一个仿真时间单位再采样。监视序列开头补一个空拍，驱动序列末尾补一个空拍，保证最后一笔也会检查。固定种子生成 100 组输入，其中 75 组有效。`join` 等待两个线程完成。

## 查看波形

`sbt test` 已启用 `withWave`。可用 GTKWave 打开 `simWorkspace/PipelinedMath/test/wave.vcd`。把 `clk`、`io_valid`、`io_done` 和 `io_result` 加入波形窗口，对照相邻上升沿。

```sh
find simWorkspace -name '*.vcd'
```

## 动手试试

去掉 `sub` 的寄存器，重新运行测试，在波形中定位首次使用了下一笔 `c` 的时刻。
