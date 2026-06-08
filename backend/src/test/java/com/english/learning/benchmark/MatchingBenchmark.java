package com.english.learning.benchmark;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 词库匹配相关算法 JMH 微基准测试
 * 模拟 MatchingService.analyzeTextDifficulty 的文本预处理与词汇提取逻辑
 * 运行: mvn clean test -Dtest=MatchingBenchmark (需先配置 JMH 插件)
 * 或: java -jar target/benchmarks.jar (若已打包)
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 2)
@Fork(1)
public class MatchingBenchmark {

    private static final String SAMPLE_TEXT = "According to the article, what is the main benefit of a consistent " +
            "morning routine? It helps you sleep better and reduces decision fatigue. Planning your day can increase " +
            "productivity by up to twenty five percent. Start small, perhaps just waking up thirty minutes earlier.";

    /** 模拟 analyzeTextDifficulty 的文本分词与去重逻辑 */
    @Benchmark
    public Set<String> extractUniqueWords() {
        String[] words = SAMPLE_TEXT.toLowerCase()
                .replaceAll("[^a-zA-Z\\s]", "")
                .split("\\s+");
        return new HashSet<>(Arrays.asList(words));
    }

    /** 模拟按空格分词（无正则） */
    @Benchmark
    public int wordCount() {
        String clean = SAMPLE_TEXT.toLowerCase().replaceAll("[^a-zA-Z\\s]", "");
        if (clean.isEmpty()) return 0;
        return clean.trim().split("\\s+").length;
    }
}
