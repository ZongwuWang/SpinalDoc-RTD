# 10　标准库

用 StreamFifo 缓冲带背压的数据流，检查顺序和握手。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Libraries](../../source/SpinalHDL/Libraries/index.rst) · [stream](../../source/SpinalHDL/Libraries/stream.rst) · [flow](../../source/SpinalHDL/Libraries/flow.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch10.Generate`，生成 `hw/gen/BufferedStream.v` 和 `hw/gen/BufferedStream.vhd`。
- `sbt test` 执行 `ch10.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] BufferedStream`。也可用 `sbt "runMain ch10.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch10/BufferedStream.scala)，再对照 [自检仿真](hw/spinal/ch10/Check.scala)。

`Stream` 的接收端用 `ready` 施加背压，只有 `valid && ready` 时才发生传输。`Flow` 缺少这一反向信号。深度为 4 的 FIFO 可以临时吸收上下游的速率差。

自检先让下游暂停 10 拍，确认上游被阻塞，再间歇拉高 `ready`。Scala 队列只在握手时更新，逐拍比对占用量，同时检查暂停期间的输出稳定性，最后确认 0 到 31 全部按序到达。

## 动手试试

把 FIFO 深度调到 8 并把 `used` 扩至 4 位，比较第一次反压出现的时刻。
