package com.example.virtualkoroutine.benchmark

import com.example.virtualkoroutine.common.BenchmarkResult
import com.example.virtualkoroutine.common.ConcurrencyScenario
import com.example.virtualkoroutine.coroutine.CoroutineScenario
import com.example.virtualkoroutine.virtualthread.PlatformThreadScenario
import com.example.virtualkoroutine.virtualthread.VirtualThreadScenario

fun main() {
    val scenarios: List<ConcurrencyScenario> = listOf(
        PlatformThreadScenario(),
        VirtualThreadScenario(),
        CoroutineScenario(),
    )

    println("=".repeat(100))
    println("  Virtual Thread vs Kotlin Coroutine Benchmark")
    println("  JDK ${System.getProperty("java.version")} | Kotlin ${KotlinVersion.CURRENT}")
    println("=".repeat(100))

    // Warmup
    println("\n[Warmup] Running warmup iterations...")
    scenarios.forEach { s ->
        s.runIoBound(100, 10)
        s.runCpuBound(100, 1_000)
    }
    println("[Warmup] Done.\n")

    // I/O Bound
    println("[Scenario] I/O Bound - 1,000 tasks, 50ms delay each")
    printComparison(scenarios.map { it.runIoBound(1_000, 50) })

    // CPU Bound
    println("[Scenario] CPU Bound - 1,000 tasks, 100K iterations each")
    printComparison(scenarios.map { it.runCpuBound(1_000, 100_000) })

    // High Concurrency
    println("[Scenario] High Concurrency - 100,000 tasks")
    printComparison(scenarios.map { it.runHighConcurrency(100_000) })

    println("=".repeat(100))
    println("  Benchmark Complete")
    println("=".repeat(100))
}

private fun printComparison(results: List<BenchmarkResult>) {
    val fmt = "  %-18s %10s %12s %10s %10s %10s %10s"
    println(String.format(fmt, "Approach", "Total(ms)", "Throughput", "Avg(ms)", "P95(ms)", "P99(ms)", "Mem(MB)"))
    println("  " + "-".repeat(86))
    results.forEach { r ->
        println(
            String.format(
                "  %-18s %,10d %,12.1f %,10.1f %,10.1f %,10.1f %,10.1f",
                r.approach, r.totalDurationMs, r.throughput,
                r.avgLatencyMs, r.p95LatencyMs, r.p99LatencyMs, r.peakMemoryMb,
            )
        )
    }
    println()
}
