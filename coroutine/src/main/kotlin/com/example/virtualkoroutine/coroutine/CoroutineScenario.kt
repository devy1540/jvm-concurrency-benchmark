package com.example.virtualkoroutine.coroutine

import com.example.virtualkoroutine.common.BenchmarkResult
import com.example.virtualkoroutine.common.BenchmarkUtils
import com.example.virtualkoroutine.common.ConcurrencyScenario
import kotlinx.coroutines.*

class CoroutineScenario : ConcurrencyScenario {
    override val name = "Coroutine"

    override fun runIoBound(taskCount: Int, ioDelayMs: Long): BenchmarkResult {
        val latencies = BenchmarkUtils.newLatencyList()
        val memBefore = BenchmarkUtils.memoryUsedMb()
        val start = System.nanoTime()

        runBlocking {
            (1..taskCount).map {
                async(Dispatchers.IO) {
                    val t = System.nanoTime()
                    delay(ioDelayMs)
                    latencies += (System.nanoTime() - t) / 1_000_000
                }
            }.awaitAll()
        }

        return BenchmarkUtils.buildResult("I/O Bound", name, taskCount, start, latencies, memBefore)
    }

    override fun runCpuBound(taskCount: Int, iterations: Int): BenchmarkResult {
        val latencies = BenchmarkUtils.newLatencyList()
        val memBefore = BenchmarkUtils.memoryUsedMb()
        val start = System.nanoTime()

        runBlocking {
            (1..taskCount).map {
                async(Dispatchers.Default) {
                    val t = System.nanoTime()
                    BenchmarkUtils.simulateCpu(iterations)
                    latencies += (System.nanoTime() - t) / 1_000_000
                }
            }.awaitAll()
        }

        return BenchmarkUtils.buildResult("CPU Bound", name, taskCount, start, latencies, memBefore)
    }

    override fun runHighConcurrency(taskCount: Int): BenchmarkResult {
        val latencies = BenchmarkUtils.newLatencyList()
        val memBefore = BenchmarkUtils.memoryUsedMb()
        val start = System.nanoTime()

        runBlocking {
            (1..taskCount).map {
                launch {
                    val t = System.nanoTime()
                    delay(1)
                    latencies += (System.nanoTime() - t) / 1_000_000
                }
            }.joinAll()
        }

        return BenchmarkUtils.buildResult("High Concurrency", name, taskCount, start, latencies, memBefore)
    }

}
