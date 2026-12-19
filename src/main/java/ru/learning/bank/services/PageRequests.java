package ru.learning.bank.services;

import org.springframework.data.domain.PageRequest;

final class PageRequests {

    private PageRequests() {}

    static PageRequest of(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page >= 0; size от 1 до 100");
        }
        // JPA принимает offset типа int.
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Номер страницы слишком велик");
        }
        return PageRequest.of(page, size);
    }
}
