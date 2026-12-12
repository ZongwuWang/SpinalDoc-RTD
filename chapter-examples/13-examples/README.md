# 13　综合示例

串联 RGB 灰度转换、定时器和 UART 发送器。

对应原文（放在 SpinalDoc-RTD 内时可用）　[Examples](../../source/SpinalHDL/Examples/index.rst) · [Simple ones/rgb_to_gray](../../source/SpinalHDL/Examples/Simple%20ones/rgb_to_gray.rst) · [Intermediates ones/uart](../../source/SpinalHDL/Examples/Intermediates%20ones/uart.rst) · [Advanced ones/timer](../../source/SpinalHDL/Examples/Advanced%20ones/timer.rst)

## 运行

本目录是独立的 sbt 工程。准备 JDK 17 和 sbt，首次运行需要下载依赖。项目固定 sbt 1.10.2、Scala 2.13.14、SpinalHDL 1.12.3。仿真另需 Verilator、GNU Make 和 C++ 编译器。

```sh
sbt run
sbt test
```

- `sbt run` 执行 `ch13.Generate`，生成 `hw/gen/GraySerial.v` 和 `hw/gen/GraySerial.vhd`。
- `sbt test` 执行 `ch13.Check`，用 Verilator 仿真，全部断言通过后输出 `[PASS] GraySerial`。也可用 `sbt "runMain ch13.Check"`。

## 跟着代码读

先看 [硬件实现](hw/spinal/ch13/GraySerial.scala)，再对照 [自检仿真](hw/spinal/ch13/Check.scala)。

这个发送器把原文中三个难度的示例串在一起。简化的灰度公式为 `(R + 2G + B) / 4`，向下取整。握手时把灰度装入 10 位移位寄存器，之后输入可以改变。`BitTimer` 每 4 拍产生一次移位脉冲。

串口空闲为高。每帧先发起始位 0，再从低到高发 8 个数据位，最后发停止位 1。发送期间 `ready` 为低。纯红输入得到 63，一帧的线上顺序为 `0 11111100 1`。仿真检查 5 种颜色，每帧逐拍核对 40 个时钟。

## 动手试试

把每位周期数从 4 调为 5，同时修改测试的内层循环，检查非二次幂分频。
