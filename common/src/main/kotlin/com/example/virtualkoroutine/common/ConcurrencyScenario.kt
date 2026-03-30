package com.example.virtualkoroutine.common

interface ConcurrencyScenario {
    val name: String
    fun runIoBound(taskCount: Int, ioDelayMs: Long): BenchmarkResult
    fun runCpuBound(taskCount: Int, iterations: Int): BenchmarkResult
    fun runHighConcurrency(taskCount: Int): BenchmarkResult
}
