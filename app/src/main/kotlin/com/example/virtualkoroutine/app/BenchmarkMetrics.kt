package com.example.virtualkoroutine.app

import com.example.virtualkoroutine.common.BenchmarkResult
import io.micrometer.core.instrument.Gauge
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Tags
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

@Component
class BenchmarkMetrics(private val registry: MeterRegistry) {

    private val runCounter = AtomicInteger(0)
    private val gaugeValues = ConcurrentHashMap<String, AtomicReference<Double>>()
    private val timeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

    fun nextRunLabel(): String {
        val id = runCounter.incrementAndGet()
        val time = LocalDateTime.now().format(timeFormatter)
        return "#$id $time"
    }

    fun record(runLabel: String, result: BenchmarkResult) {
        val approach = result.approach.lowercase().replace(" ", "_")
        val scenario = result.scenarioName.lowercase().replace(" ", "_").replace("/", "")

        // Per-run metrics (리포트 뷰)
        val taskLabel = result.taskCount.toString()
        val runTags = Tags.of("run", runLabel, "approach", approach, "scenario", scenario, "tasks", taskLabel)
        gauge("benchmark.duration.ms", runTags, result.totalDurationMs.toDouble())
        gauge("benchmark.throughput", runTags, result.throughput)
        gauge("benchmark.latency.avg", runTags, result.avgLatencyMs)
        gauge("benchmark.latency.p95", runTags, result.p95LatencyMs)
        gauge("benchmark.latency.p99", runTags, result.p99LatencyMs)
        gauge("benchmark.memory.mb", runTags, result.peakMemoryMb)

        // Trend metrics (추이 뷰 - 같은 조건끼리 그룹, run 없이 덮어씀)
        val trendTags = Tags.of("approach", approach, "scenario", scenario, "tasks", taskLabel)
        gauge("benchmark.trend.throughput", trendTags, result.throughput)
        gauge("benchmark.trend.duration.ms", trendTags, result.totalDurationMs.toDouble())
        gauge("benchmark.trend.memory.mb", trendTags, result.peakMemoryMb)
    }

    fun recordRunInfo(runLabel: String, taskCount: Int, ioDelayMs: Long, cpuIterations: Int, concurrencyTasks: Int) {
        val runTags = Tags.of("run", runLabel)
        gauge("benchmark.run.info", runTags, 1.0)
        gauge("benchmark.run.task.count", runTags, taskCount.toDouble())
        gauge("benchmark.run.io.delay.ms", runTags, ioDelayMs.toDouble())
        gauge("benchmark.run.cpu.iterations", runTags, cpuIterations.toDouble())
        gauge("benchmark.run.concurrency.tasks", runTags, concurrencyTasks.toDouble())
    }

    private fun gauge(name: String, tags: Tags, value: Double) {
        val key = "$name|$tags"
        val ref = gaugeValues.computeIfAbsent(key) {
            AtomicReference(0.0).also { r ->
                Gauge.builder(name) { r.get() }
                    .tags(tags)
                    .register(registry)
            }
        }
        ref.set(value)
    }
}
