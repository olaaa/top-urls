package com.olga.topurls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class CliOptionsTest {

    @Test
    void usesTopTenInMemoryByDefault() {
        CliOptions options = CliOptions.parse(new String[]{"access.log"});

        assertThat(options.logPath()).isEqualTo(Path.of("access.log"));
        assertThat(options.topSize()).isEqualTo(10);
        assertThat(options.partitioned()).isFalse();
    }

    @Test
    void readsTopAndParts() {
        CliOptions options = CliOptions.parse(new String[]{"access.log", "--top", "3", "--parts", "8"});

        assertThat(options.topSize()).isEqualTo(3);
        assertThat(options.partCount()).isEqualTo(8);
        assertThat(options.partitioned()).isTrue();
    }

    @Test
    void rejectsZeroParts() {
        assertThatThrownBy(() -> CliOptions.parse(new String[]{"access.log", "--parts", "0"}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("--parts");
    }

    @Test
    void rejectsUnknownOption() {
        assertThatThrownBy(() -> CliOptions.parse(new String[]{"access.log", "--fast", "yes"}))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
