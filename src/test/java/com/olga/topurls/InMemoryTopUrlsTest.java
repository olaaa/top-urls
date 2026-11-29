package com.olga.topurls;

import static com.olga.topurls.support.AccessLogLines.badRequestLine;
import static com.olga.topurls.support.AccessLogLines.line;
import static com.olga.topurls.support.AccessLogLines.repeated;
import static com.olga.topurls.support.AccessLogLines.truncatedLine;
import static org.assertj.core.api.Assertions.assertThat;

import com.olga.topurls.support.LogFiles;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InMemoryTopUrlsTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void countsMethodAndPathWithoutQueryString() throws IOException {
        List<String> logLines = new ArrayList<>();
        logLines.addAll(repeated("GET /api/users/5", 2));
        logLines.add(line("GET /api/users/5?expand=roles"));
        logLines.add(line("DELETE /api/users/5"));
        logLines.addAll(repeated("POST /login", 2));
        Path logPath = LogFiles.write(temporaryDirectory, logLines);

        TopUrlsResult result = InMemoryTopUrls.find(logPath, 10);

        assertThat(result.top()).containsExactly(
                new UrlCount("GET /api/users/5", 3),
                new UrlCount("POST /login", 2),
                new UrlCount("DELETE /api/users/5", 1));
    }

    @Test
    void skipsBrokenLinesAndCountsThem() throws IOException {
        List<String> logLines = List.of(line("GET /health"), badRequestLine(), truncatedLine(), line("GET /health"));
        Path logPath = LogFiles.write(temporaryDirectory, logLines);

        TopUrlsResult result = InMemoryTopUrls.find(logPath, 10);

        assertThat(result.top()).containsExactly(new UrlCount("GET /health", 2));
        assertThat(result.totalLines()).isEqualTo(4);
        assertThat(result.skippedLines()).isEqualTo(2);
    }

    @Test
    void returnsEmptyTopForEmptyLog() throws IOException {
        Path logPath = LogFiles.write(temporaryDirectory, List.of());

        TopUrlsResult result = InMemoryTopUrls.find(logPath, 10);

        assertThat(result.top()).isEmpty();
        assertThat(result.totalLines()).isZero();
    }
}
