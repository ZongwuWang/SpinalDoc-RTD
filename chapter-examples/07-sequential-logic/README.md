# 07　时序逻辑

用寄存器和同步 RAM 实现带读有效信号的存储器。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Sequential logic](../../source/SpinalHDL/Sequential%20logic/index.rst) · [registers](../../source/SpinalHDL/Sequential%20logic/registers.rst) · [memory](../../source/SpinalHDL/Sequential%20logic/memory.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch07.Generate`，生成 `hw/gen/SampleStore.v` 和 `hw/gen/SampleStore.vhd`。
- `sbt test` 执行 `ch07.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] SampleStore`。也可用 `sbt "runMain ch07.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch07/SampleStore.scala)，再对照 [自检仿真](hw/spinal/ch07/Check.scala)。

地址与请求在上升沿采样。`readSync` 的输出和 `RegNext(acceptRead)` 一起在沿后更新。只有 `valid = 1` 时才读取 `q`。复位仅清除有效位，不会初始化 RAM。

自检先写满 16 个地址，再逆序读回。随后向地址 7 同时发出读和写，检查该拍无读响应，空闲一拍后再次读取应得到 `0x5A`。

## 动手试试

增加读写地址各一个，允许不同地址同时读写，给同地址冲突保留明确的优先级。
