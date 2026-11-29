package com.olga.topurls;

import static com.olga.topurls.support.AccessLogLines.badRequestLine;
import static com.olga.topurls.support.AccessLogLines.line;
import static com.olga.topurls.support.AccessLogLines.repeated;
import static org.assertj.core.api.Assertions.assertThat;

import com.olga.topurls.support.LogFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HashPartitionerTest {

    @TempDir
    Path temporaryDirectory;

    /* У "POST /orders" отрицательный hashCode: % дал бы −2, floorMod даёт номер от 0 до 2 */
    @Test
    void partIndexIsNeverNegative() {
        String url = "POST /orders";

        assertThat(url.hashCode() % 3).isNegative();
        assertThat(HashPartitioner.partIndexOf(url, 3)).isBetween(0, 2);
    }

    @Test
    void sameUrlAlwaysGoesToSamePart() throws IOException {
        List<String> logLines = new ArrayList<>();
        logLines.addAll(repeated("GET /login", 3));
        logLines.addAll(repeated("POST /orders", 4));
        logLines.addAll(repeated("GET /api/users/5", 2));
        logLines.add(line("DELETE /api/users/5"));
        logLines.add(line("GET /health"));
        Path logPath = LogFiles.write(temporaryDirectory, logLines);

        PartitionedLog partitionedLog = HashPartitioner.split(logPath, temporaryDirectory, 3);

        for (String url : List.of("GET /login", "POST /orders", "GET /api/users/5", "DELETE /api/users/5", "GET /health")) {
            int partsWithUrl = 0;
            for (Path partPath : partitionedLog.partPaths()) {
                if (Files.readAllLines(partPath).contains(url)) {
                    partsWithUrl++;
                }
            }
            assertThat(partsWithUrl).as(url).isEqualTo(1);
        }
    }

    @Test
    void writesKeysNotLogLines() throws IOException {
        Path logPath = LogFiles.write(temporaryDirectory, List.of(line("GET /health?verbose=1")));

        PartitionedLog partitionedLog = HashPartitioner.split(logPath, temporaryDirectory, 1);

        assertThat(Files.readAllLines(partitionedLog.partPaths().getFirst())).containsExactly("GET /health");
    }

    @Test
    void countsSkippedLines() throws IOException {
        Path logPath = LogFiles.write(temporaryDirectory, List.of(line("GET /health"), badRequestLine()));

        PartitionedLog partitionedLog = HashPartitioner.split(logPath, temporaryDirectory, 2);

        assertThat(partitionedLog.totalLines()).isEqualTo(2);
        assertThat(partitionedLog.skippedLines()).isEqualTo(1);
    }
}
