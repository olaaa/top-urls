package com.olga.topurls;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/*
 * Top-K на куче: k наибольших счётчиков за O(n log k) времени и O(k) дополнительной памяти.
 * В куче не больше k записей, в корне — наименьший счётчик среди них, порог входа в топ.
 * Запись заменяет корень, только если её счётчик строго больше: при равных счётчиках на границе
 * в топ попадают те, кто раньше в порядке обхода.
 */
public final class TopK {

    private TopK() {
    }

    public static List<UrlCount> top(Iterable<UrlCount> urlCounts, int topSize) {
        if (topSize <= 0) {
            throw new IllegalArgumentException("Размер топа должен быть больше нуля: " + topSize);
        }
        PriorityQueue<UrlCount> heap = new PriorityQueue<>(Comparator.comparingLong(UrlCount::count));
        for (UrlCount urlCount : urlCounts) {
            if (heap.size() < topSize) {
                heap.offer(urlCount);
            } else if (urlCount.count() > heap.peek().count()) {
                heap.poll();
                heap.offer(urlCount);
            }
        }
        /* poll отдаёт от меньшего счётчика к большему, поэтому каждую запись ставим в начало списка */
        List<UrlCount> result = new ArrayList<>(heap.size());
        while (!heap.isEmpty()) {
            result.addFirst(heap.poll());
        }
        return result;
    }

    public static List<UrlCount> top(Map<String, Long> countsByUrl, int topSize) {
        Iterable<UrlCount> urlCounts = () -> countsByUrl.entrySet().stream()
                .map(entry -> new UrlCount(entry.getKey(), entry.getValue()))
                .iterator();
        return top(urlCounts, topSize);
    }
}
