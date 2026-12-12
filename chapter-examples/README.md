# SpinalDoc-RTD 章节实验

按 [文档目录](../source/index.rst) 的 16 个一级章节排序，每章用一项实验串起代表性小节。各章都包含硬件、仿真、中文说明和独立的 sbt 配置。可将任一章节目录复制到空目录中运行，无需克隆其他项目。

## 第一次运行

使用 JDK 17 和 sbt，首次构建需联网下载依赖。生成 RTL 不需要模拟器。要运行自检，请另备 Verilator、GNU Make 和 C++ 编译器，确保命令行能找到 `verilator`、`make` 和 `g++`。本套示例使用 Scala 2.13.14、SpinalHDL 1.12.3、sbt 1.10.2，验证环境为 JDK 17 和 Verilator 5.038。

在本目录打开终端，先试第 2 章。

```sh
cd 02-introduction
sbt run test
```

生成的 `hw/gen/FlagCounter.v` 和 `hw/gen/FlagCounter.vhd` 描述同一电路。仿真在 `simWorkspace/` 中重新生成 Verilog，看到 `[PASS] FlagCounter` 即通过。只生成 RTL 可执行 `sbt run`，只做自检可执行 `sbt test`。

## 选一章

| 章 | 讲义与操作步骤 | 顶层 | 实验内容 |
| --- | --- | --- | --- |
| 01 | [前言](01-foreword/README.md) | `RegisterKinds` | 对照组合逻辑、无复位寄存器和带复位寄存器。 |
| 02 | [简介](02-introduction/README.md) | `FlagCounter` | 用两个条件输入控制 8 位计数器及其零值标志。 |
| 03 | [快速入门](03-getting-started/README.md) | `ParityBank` | 用 Scala 参数和循环生成多路奇偶校验电路。 |
| 04 | [数据类型](04-data-types/README.md) | `SampleDecoder` | 将打包字节解码为通道号、标志和有符号样本。 |
| 05 | [结构化设计](05-structuring/README.md) | `DualLimiter` | 用参数、子组件和 Area 组织双通道限幅器。 |
| 06 | [赋值语义](06-semantic/README.md) | `PriorityAlu` | 观察默认赋值、分支选择和高优先级覆盖。 |
| 07 | [时序逻辑](07-sequential-logic/README.md) | `SampleStore` | 用寄存器和同步 RAM 实现带读有效信号的存储器。 |
| 08 | [设计错误](08-design-errors/README.md) | `SafeNarrow` | 复现位宽不匹配，再验证显式截断与溢出提示。 |
| 09 | [其他语言特性](09-other-language-features/README.md) | `PacketGuard` | 用 Cat 打包字段，用硬件断言检查背压期间的数据稳定性。 |
| 10 | [标准库](10-libraries/README.md) | `BufferedStream` | 用 StreamFifo 缓冲带背压的数据流，检查顺序和握手。 |
| 11 | [仿真](11-simulation/README.md) | `PipelinedMath` | 用并行激励和监视线程验证两级流水线，保存波形。 |
| 12 | [形式验证](12-formal-verification/README.md) | `LimitedCounter` | 验证带使能的饱和计数器始终处于 2 到 10 之间。 |
| 13 | [综合示例](13-examples/README.md) | `GraySerial` | 串联 RGB 灰度转换、定时器和 UART 发送器。 |
| 14 | [历史设计](14-legacy/README.md) | `PinsecMap` | 复现旧版 Pinsec 的地址映射，定位 RAM、SDRAM 和 APB 外设。 |
| 15 | [杂项](15-miscellaneous/README.md) | `StatusWord` | 用明确的端口方向和位区间拼装状态字，避开常见层次错误。 |
| 16 | [开发者专区](16-developers-area/README.md) | `AdderTree` | 编写只读编译阶段，遍历网表并统计加法表达式。 |

## 批量运行

在含有 `check.sh` 的目录下执行。脚本按指定顺序进入各章单独调用 sbt，遇到失败即退出。省略章节编号会运行全部 16 章。

```sh
./check.sh
./check.sh rtl
./check.sh test 04 06 10
./check.sh all 11 12
```

第 8 章的两个预期失败入口、第 12 章的形式验证和第 14 章的完整 Pinsec 生成均为单独命令，见各章 README。第 11 章的自检会保留波形。

## 如何阅读和修改

- [官方 SpinalTemplateSbt](https://github.com/SpinalHDL/SpinalTemplateSbt) 提供了目录和构建方式的参考。这里每章把设计和 `Generate` 放在 `hw/spinal/chNN/<顶层名>.scala`，把参考模型与断言放在同目录的 `Check.scala`。`NN` 是两位章节编号。
- `build.sbt` 选择默认运行入口，把 `test` 绑定到自检程序。也可以用 `sbt "runMain ch02.Generate"` 这样的完整类名在对应章节内运行。
- 修改位宽、时序或协议时，先写出期望的样例值，再更新参考模型。若自检失败，先看断言位置和输入，再检查采样沿、复位与截断行为。
- 仓库原有 `examples/` 供正文引用，其依赖配置与这些独立工程分开。这里的示例覆盖每一章的代表性主题，不逐页复制所有代码片段。
