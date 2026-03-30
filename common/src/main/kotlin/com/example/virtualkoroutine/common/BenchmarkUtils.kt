package com.example.virtualkoroutine.common

import java.util.Collections

object BenchmarkUtils {

    fun simulateIo(delayMs: Long) {
        Thread.sleep(delayMs)
    }

    fun simulateCpu(iterations: Int): Long {
        var sum = 0L
        for (i in 1..iterations) {
            sum += i.toLong() * i
        }
        return sum
    }

    fun memoryUsedMb(): Double {
        val rt = Runtime.getRuntime()
        return (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0)
    }

    fun percentile(sorted: List<Long>, pct: Double): Double {
        if (sorted.isEmpty()) return 0.0
        val idx = ((pct / 100.0) * (sorted.size - 1)).toInt().coerceIn(0, sorted.size - 1)
        return sorted[idx].toDouble()
    }

    fun buildResult(
        scenarioName: String,
        approach: String,
        taskCount: Int,
        startNano: Long,
        latencies: List<Long>,
        memBefore: Double,
    ): BenchmarkResult {
        val totalMs = (System.nanoTime() - startNano) / 1_000_000
        val sorted = latencies.sorted()
        return BenchmarkResult(
            scenarioName = scenarioName,
            approach = approach,
            taskCount = taskCount,
            totalDurationMs = totalMs,
            throughput = if (totalMs > 0) taskCount * 1000.0 / totalMs else 0.0,
            avgLatencyMs = if (latencies.isNotEmpty()) latencies.average() else 0.0,
            p95LatencyMs = percentile(sorted, 95.0),
            p99LatencyMs = percentile(sorted, 99.0),
            peakMemoryMb = (memoryUsedMb() - memBefore).coerceAtLeast(0.0),
        )
    }

    fun newLatencyList(): MutableList<Long> = Collections.synchronizedList(mutableListOf())
}
