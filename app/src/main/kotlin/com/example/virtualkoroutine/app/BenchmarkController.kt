package com.example.virtualkoroutine.app

import com.example.virtualkoroutine.common.BenchmarkResult
import com.example.virtualkoroutine.coroutine.CoroutineScenario
import com.example.virtualkoroutine.virtualthread.PlatformThreadScenario
import com.example.virtualkoroutine.virtualthread.VirtualThreadScenario
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

data class BenchmarkReport(
    val runLabel: String,
    val timestamp: String,
    val taskCount: Int,
    val results: Map<String, List<BenchmarkResult>>,
)

@RestController
@RequestMapping("/api/benchmark")
class BenchmarkController(private val metrics: BenchmarkMetrics) {

    private val platformThread = PlatformThreadScenario()
    private val virtualThread = VirtualThreadScenario()
    private val coroutine = CoroutineScenario()

    @GetMapping("/run")
    fun run(
        @RequestParam(defaultValue = "1000") taskCount: Int,
        @RequestParam(defaultValue = "50") ioDelayMs: Long,
        @RequestParam(defaultValue = "100000") cpuIterations: Int,
        @RequestParam(defaultValue = "10000") concurrencyTasks: Int,
    ): BenchmarkReport {
        val runLabel = metrics.nextRunLabel()

        val ioResults = listOf(
            platformThread.runIoBound(taskCount, ioDelayMs),
            virtualThread.runIoBound(taskCount, ioDelayMs),
            coroutine.runIoBound(taskCount, ioDelayMs),
        )
        val cpuResults = listOf(
            platformThread.runCpuBound(taskCount, cpuIterations),
            virtualThread.runCpuBound(taskCount, cpuIterations),
            coroutine.runCpuBound(taskCount, cpuIterations),
        )
        val concResults = listOf(
            platformThread.runHighConcurrency(concurrencyTasks),
            virtualThread.runHighConcurrency(concurrencyTasks),
            coroutine.runHighConcurrency(concurrencyTasks),
        )

        val allResults = ioResults + cpuResults + concResults
        allResults.forEach { metrics.record(runLabel, it) }
        metrics.recordRunInfo(runLabel, taskCount, ioDelayMs, cpuIterations, concurrencyTasks)

        return BenchmarkReport(
            runLabel = runLabel,
            timestamp = LocalDateTime.now().toString(),
            taskCount = taskCount,
            results = mapOf(
                "io" to ioResults,
                "cpu" to cpuResults,
                "concurrency" to concResults,
            ),
        )
    }

    @GetMapping("/io")
    fun ioBound(
        @RequestParam(defaultValue = "1000") taskCount: Int,
        @RequestParam(defaultValue = "50") delayMs: Long,
    ): List<BenchmarkResult> = listOf(
        virtualThread.runIoBound(taskCount, delayMs),
        coroutine.runIoBound(taskCount, delayMs),
    )

    @GetMapping("/cpu")
    fun cpuBound(
        @RequestParam(defaultValue = "1000") taskCount: Int,
        @RequestParam(defaultValue = "100000") iterations: Int,
    ): List<BenchmarkResult> = listOf(
        virtualThread.runCpuBound(taskCount, iterations),
        coroutine.runCpuBound(taskCount, iterations),
    )

    @GetMapping("/concurrency")
    fun highConcurrency(
        @RequestParam(defaultValue = "100000") taskCount: Int,
    ): List<BenchmarkResult> = listOf(
        virtualThread.runHighConcurrency(taskCount),
        coroutine.runHighConcurrency(taskCount),
    )
}
