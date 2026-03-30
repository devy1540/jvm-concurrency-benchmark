package com.example.virtualkoroutine.common

data class BenchmarkResult(
    val scenarioName: String,
    val approach: String,
    val taskCount: Int,
    val totalDurationMs: Long,
    val throughput: Double,
    val avgLatencyMs: Double,
    val p95LatencyMs: Double,
    val p99LatencyMs: Double,
    val peakMemoryMb: Double,
)
