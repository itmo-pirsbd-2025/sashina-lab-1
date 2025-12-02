package ru.spb.itmo.pirsbd.asashina.benchmark;

import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.BenchmarkParams;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import ru.spb.itmo.pirsbd.asashina.core.SimilarSentencesProcessorV1;
import ru.spb.itmo.pirsbd.asashina.core.SimilarSentencesProcessorV2;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
public class LSHBenchmark {

    private static final int K = 8;
    private static final int RESOLUTION = 100;
    private static final int BANDS = 20;

    private static final EasyRandom EASY_RANDOM = new EasyRandom(
            new EasyRandomParameters()
                    .stringLengthRange(10, 100)
                    .seed(new Date().getTime()));

    private Set<String> data;
    private String currentBenchmark;

    @Setup(Level.Iteration)
    public void setUp(BenchmarkParams params) {
        currentBenchmark = params.getBenchmark();
        data = new HashSet<>();
        if (currentBenchmark.contains("Seven")) {
            for (var i = 0; i < 750; i++) {
                data.add(EASY_RANDOM.nextObject(String.class));
            }
        } else if (currentBenchmark.endsWith("Five")) {
            for (var i = 0; i < 500; i++) {
                data.add(EASY_RANDOM.nextObject(String.class));
            }
        } else {
            for (var i = 0; i < 250; i++) {
                data.add(EASY_RANDOM.nextObject(String.class));
            }
        }
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 3, time = 1)
    @Measurement(iterations = 10, time = 1)
    @Fork(value = 2, warmups = 1)
    public void insertSevenHundredRandomDataV1(Blackhole blackhole) {
        var processor = new SimilarSentencesProcessorV1(data, K, RESOLUTION, BANDS);
        blackhole.consume(processor);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 3, time = 1)
    @Measurement(iterations = 10, time = 1)
    @Fork(value = 2, warmups = 1)
    public void insertFiveHundredRandomDataV1(Blackhole blackhole) {
        var processor = new SimilarSentencesProcessorV1(data, K, RESOLUTION, BANDS);
        blackhole.consume(processor);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 3, time = 1)
    @Measurement(iterations = 10, time = 1)
    @Fork(value = 2, warmups = 1)
    public void insertTwoHundredRandomDataV1(Blackhole blackhole) {
        var processor = new SimilarSentencesProcessorV1(data, K, RESOLUTION, BANDS);
        blackhole.consume(processor);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 3, time = 1)
    @Measurement(iterations = 10, time = 1)
    @Fork(value = 2, warmups = 1)
    public void insertSevenHundredRandomDataV2(Blackhole blackhole) {
        var processor = new SimilarSentencesProcessorV2(data, K, RESOLUTION, BANDS);
        blackhole.consume(processor);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 3, time = 1)
    @Measurement(iterations = 10, time = 1)
    @Fork(value = 2, warmups = 1)
    public void insertFiveHundredRandomDataV2(Blackhole blackhole) {
        var processor = new SimilarSentencesProcessorV2(data, K, RESOLUTION, BANDS);
        blackhole.consume(processor);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 3, time = 1)
    @Measurement(iterations = 10, time = 1)
    @Fork(value = 2, warmups = 1)
    public void insertTwoHundredRandomDataV2(Blackhole blackhole) {
        var processor = new SimilarSentencesProcessorV2(data, K, RESOLUTION, BANDS);
        blackhole.consume(processor);
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(LSHBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }

}
