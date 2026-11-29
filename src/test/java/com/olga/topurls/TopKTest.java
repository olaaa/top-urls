package com.olga.topurls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TopKTest {

    /* Пример из разбора: d=1, b=2, a=5, c=9, e=7, топ-3 */
    @Test
    void returnsLargestCountsFromLargestToSmallest() {
        Map<String, Long> countsByUrl = new LinkedHashMap<>();
        countsByUrl.put("/d", 1L);
        countsByUrl.put("/b", 2L);
        countsByUrl.put("/a", 5L);
        countsByUrl.put("/c", 9L);
        countsByUrl.put("/e", 7L);

        assertThat(TopK.top(countsByUrl, 3)).containsExactly(
                new UrlCount("/c", 9),
                new UrlCount("/e", 7),
                new UrlCount("/a", 5));
    }

    @Test
    void returnsEverythingWhenFewerThanTopSize() {
        Map<String, Long> countsByUrl = Map.of("/a", 3L, "/b", 1L);

        assertThat(TopK.top(countsByUrl, 10)).containsExactly(
                new UrlCount("/a", 3),
                new UrlCount("/b", 1));
    }

    /* 12 URL с одинаковым счётчиком: строгое > оставляет в топе ровно 10 из них */
    @Test
    void keepsExactlyTopSizeWhenCountsAreTied() {
        Map<String, Long> countsByUrl = new HashMap<>();
        for (int pageNumber = 1; pageNumber <= 12; pageNumber++) {
            countsByUrl.put("/page-" + pageNumber, 10_000L);
        }

        List<UrlCount> top = TopK.top(countsByUrl, 10);

        assertThat(top).hasSize(10).allMatch(urlCount -> urlCount.count() == 10_000);
    }

    @Test
    void selectsTopFromSmallTops() {
        List<UrlCount> partTops = new ArrayList<>(List.of(
                new UrlCount("GET /login", 3),
                new UrlCount("POST /orders", 4),
                new UrlCount("GET /api/users/5", 2),
                new UrlCount("GET /health", 1)));

        assertThat(TopK.top(partTops, 2)).containsExactly(
                new UrlCount("POST /orders", 4),
                new UrlCount("GET /login", 3));
    }

    @Test
    void rejectsNonPositiveTopSize() {
        assertThatThrownBy(() -> TopK.top(Map.of("/a", 1L), 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
