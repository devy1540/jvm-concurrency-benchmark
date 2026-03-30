package com.example.virtualkoroutine.virtualthread;

import com.example.virtualkoroutine.common.BenchmarkResult;
import com.example.virtualkoroutine.common.BenchmarkUtils;
import com.example.virtualkoroutine.common.ConcurrencyScenario;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PlatformThreadScenario implements ConcurrencyScenario {

    private final int poolSize = Runtime.getRuntime().availableProcessors();

    @Override
    public String getName() {
        return "Platform Thread";
    }

    @Override
    public BenchmarkResult runIoBound(int taskCount, long ioDelayMs) {
        List<Long> latencies = BenchmarkUtils.INSTANCE.newLatencyList();
        double memBefore = BenchmarkUtils.INSTANCE.memoryUsedMb();
        long start = System.nanoTime();

        try (var executor = Executors.newFixedThreadPool(poolSize)) {
            var futures = new ArrayList<Future<?>>();
            for (int i = 0; i < taskCount; i++) {
                futures.add(executor.submit(() -> {
                    long t = System.nanoTime();
                    BenchmarkUtils.INSTANCE.simulateIo(ioDelayMs);
                    latencies.add((System.nanoTime() - t) / 1_000_000);
                }));
            }
            waitAll(futures);
        }

        return BenchmarkUtils.INSTANCE.buildResult(
                "I/O Bound", getName(), taskCount, start, latencies, memBefore);
    }

    @Override
    public BenchmarkResult runCpuBound(int taskCount, int iterations) {
        List<Long> latencies = BenchmarkUtils.INSTANCE.newLatencyList();
        double memBefore = BenchmarkUtils.INSTANCE.memoryUsedMb();
        long start = System.nanoTime();

        try (var executor = Executors.newFixedThreadPool(poolSize)) {
            var futures = new ArrayList<Future<?>>();
            for (int i = 0; i < taskCount; i++) {
                futures.add(executor.submit(() -> {
                    long t = System.nanoTime();
                    BenchmarkUtils.INSTANCE.simulateCpu(iterations);
                    latencies.add((System.nanoTime() - t) / 1_000_000);
                }));
            }
            waitAll(futures);
        }

        return BenchmarkUtils.INSTANCE.buildResult(
                "CPU Bound", getName(), taskCount, start, latencies, memBefore);
    }

    @Override
    public BenchmarkResult runHighConcurrency(int taskCount) {
        List<Long> latencies = BenchmarkUtils.INSTANCE.newLatencyList();
        double memBefore = BenchmarkUtils.INSTANCE.memoryUsedMb();
        long start = System.nanoTime();

        try (var executor = Executors.newFixedThreadPool(poolSize)) {
            var futures = new ArrayList<Future<?>>();
            for (int i = 0; i < taskCount; i++) {
                futures.add(executor.submit(() -> {
                    try {
                        long t = System.nanoTime();
                        Thread.sleep(1);
                        latencies.add((System.nanoTime() - t) / 1_000_000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
            waitAll(futures);
        }

        return BenchmarkUtils.INSTANCE.buildResult(
                "High Concurrency", getName(), taskCount, start, latencies, memBefore);
    }


    private static void waitAll(List<Future<?>> futures) {
        for (var future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
