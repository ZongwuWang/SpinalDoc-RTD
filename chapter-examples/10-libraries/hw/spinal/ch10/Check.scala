package ch10

import spinal.core._
import spinal.core.sim._

object Check extends App {
  SimConfig.withVerilator.compile(new BufferedStream).doSim { dut =>
    SimTimeout(50000)
    val source = dut.io.source
    val sink = dut.io.sink
    source.valid #= false
    source.payload #= 0
    sink.ready #= false
    dut.clockDomain.forkStimulus(10)
    dut.clockDomain.waitSampling()
    sleep(1)

    val expected = scala.collection.mutable.Queue.empty[Int]
    var sent = 0
    var received = 0
    var blocked = false
    var held: Option[Int] = None
    for (cycle <- 0 until 120) {
      source.valid #= sent < 32
      source.payload #= sent
      sink.ready #= (cycle >= 10 && cycle % 3 != 0)
      sleep(1)
      // 在上升沿之前记录双方即将握手的数据。
      val push = source.valid.toBoolean && source.ready.toBoolean
      val pop = sink.valid.toBoolean && sink.ready.toBoolean
      if (source.valid.toBoolean && !source.ready.toBoolean) blocked = true
      held.foreach(x => assert(sink.valid.toBoolean && sink.payload.toInt == x))
      held = if (sink.valid.toBoolean && !pop) Some(sink.payload.toInt) else None
      if (pop) {
        assert(expected.nonEmpty && sink.payload.toInt == expected.dequeue())
        received += 1
      }
      if (push) {
        expected.enqueue(sent)
        sent += 1
      }
      dut.clockDomain.waitSampling()
      sleep(1)
      assert(dut.io.used.toInt == expected.size, s"cycle=$cycle")
    }
    assert(blocked && sent == 32 && received == 32 && expected.isEmpty)
  }
  println("[PASS] BufferedStream")
}
