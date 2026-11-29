package com.olga.topurls.sample;

import static org.assertj.core.api.Assertions.assertThat;

import com.olga.topurls.AccessLogParser;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

class SampleLogGeneratorTest {

    @Test
    void generatesRequestedNumberOfDistinctLines() {
        List<String> logLines = SampleLogGenerator.generate(1_000, 42);

        assertThat(logLines).hasSize(1_000);
        assertThat(new HashSet<>(logLines)).hasSize(1_000);
    }

    @Test
    void sameSeedGivesSameLog() {
        assertThat(SampleLogGenerator.generate(100, 42)).isEqualTo(SampleLogGenerator.generate(100, 42));
    }

    @Test
    void mostLinesAreValidAndSomeAreBroken() {
        List<String> logLines = SampleLogGenerator.generate(1_000, 42);

        long brokenLines = logLines.stream().filter(logLine -> AccessLogParser.urlOf(logLine).isEmpty()).count();

        assertThat(brokenLines).isBetween(1L, 50L);
    }
}
