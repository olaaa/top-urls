package com.olga.topurls;

import static com.olga.topurls.support.AccessLogLines.line;
import static com.olga.topurls.support.AccessLogLines.repeated;
import static org.assertj.core.api.Assertions.assertThat;

import com.olga.topurls.sample.SampleLogGenerator;
import com.olga.topurls.support.LogFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PartitionedTopUrlsTest {

    @TempDir
    Path temporaryDirectory;

    /* Пример из разбора: 11 строк, 3 части, топ-2 */
    @Test
    void mergesTopsOfParts() throws IOException {
        List<String> logLines = new ArrayList<>();
        logLines.addAll(repeated("GET /login", 3));
        logLines.addAll(repeated("POST /orders", 4));
        logLines.addAll(repeated("GET /api/users/5", 2));
        logLines.add(line("DELETE /api/users/5"));
        logLines.add(line("GET /health"));
        Path logPath = LogFiles.write(temporaryDirectory, logLines);

        TopUrlsResult result = PartitionedTopUrls.find(logPath, temporaryDirectory, 3, 2);

        assertThat(result.top()).containsExactly(
                new UrlCount("POST /orders", 4),
                new UrlCount("GET /login", 3));
    }

    /*
     * На логе из генератора ответ с частями совпадает с ответом в памяти.
     * Сравниваются счётчики по местам и сами счётчики каждого URL: при равных счётчиках
     * на границе топа оба способа могут взять разные URL, и оба ответа верны.
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 3, 8})
    void matchesInMemoryResult(int partCount) throws IOException {
        Path logPath = LogFiles.write(temporaryDirectory, SampleLogGenerator.generate(1_000, 7));
        Map<String, Long> countsByUrl = UrlCounter.countLog(logPath).countsByUrl();
        Path workDirectory = Files.createDirectory(temporaryDirectory.resolve("parts"));

        TopUrlsResult partitioned = PartitionedTopUrls.find(logPath, workDirectory, partCount, 10);
        TopUrlsResult inMemory = InMemoryTopUrls.find(logPath, 10);

        assertThat(partitioned.top()).extracting(UrlCount::count)
                .containsExactlyElementsOf(inMemory.top().stream().map(UrlCount::count).toList());
        assertThat(partitioned.top()).allMatch(urlCount -> countsByUrl.get(urlCount.url()) == urlCount.count());
        assertThat(partitioned.skippedLines()).isEqualTo(inMemory.skippedLines());
    }

    @Test
    void deletesPartFiles() throws IOException {
        Path logPath = LogFiles.write(temporaryDirectory, repeated("GET /health", 5));
        Path workDirectory = Files.createDirectory(temporaryDirectory.resolve("parts"));

        PartitionedTopUrls.find(logPath, workDirectory, 4, 10);

        try (Stream<Path> leftFiles = Files.list(workDirectory)) {
            assertThat(leftFiles).isEmpty();
        }
    }
}
