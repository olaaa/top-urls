package com.olga.topurls;

import static com.olga.topurls.support.AccessLogLines.badRequestLine;
import static com.olga.topurls.support.AccessLogLines.line;
import static com.olga.topurls.support.AccessLogLines.truncatedLine;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AccessLogParserTest {

    @Test
    void returnsMethodAndPath() {
        assertThat(AccessLogParser.urlOf(line("GET /api/users/5"))).contains("GET /api/users/5");
    }

    @Test
    void dropsQueryString() {
        assertThat(AccessLogParser.urlOf(line("GET /api/users/5?expand=roles"))).contains("GET /api/users/5");
    }

    @Test
    void keepsMethodInKey() {
        assertThat(AccessLogParser.urlOf(line("DELETE /api/users/5"))).contains("DELETE /api/users/5");
    }

    @Test
    void ignoresSpacesInUserAgent() {
        String logLine = "10.0.0.7 - - [29/Nov/2026:07:00:01 +0300] \"POST /login HTTP/1.1\" 302 0 \"-\" \"Mozilla/5.0 (X11; Linux)\"";

        assertThat(AccessLogParser.urlOf(logLine)).contains("POST /login");
    }

    @Test
    void skipsBadRequestLine() {
        assertThat(AccessLogParser.urlOf(badRequestLine())).isEmpty();
    }

    @Test
    void skipsTruncatedLine() {
        assertThat(AccessLogParser.urlOf(truncatedLine())).isEmpty();
    }

    @Test
    void skipsEmptyLine() {
        assertThat(AccessLogParser.urlOf("")).isEmpty();
    }
}
