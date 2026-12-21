package com.ngodms.common.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Helper that safely builds a Spring Pageable from raw HTTP query parameters.
 *
 * Clients send: ?page=0&size=20&sort=title,desc
 * This class validates and sanitises all three values before they touch the DB.
 *
 * Key safety rule: the sort column is checked against a whitelist — the client
 * cannot sort by an arbitrary Java field or trigger an SQL injection via a sort parameter.
 */
public final class Paging {

    // No page can return more than 200 items — prevents someone requesting 100 000 rows.
    public static final int MAX_PAGE_SIZE = 200;

    // Default page size when the caller omits or sends 0 for size.
    private static final int DEFAULT_PAGE_SIZE = 20;

    private Paging() {} // utility class — never instantiated

    /**
     * @param page             zero-based page number from the request
     * @param size             how many items per page
     * @param sort             e.g. "title,desc" or "createdAt" (direction defaults to asc)
     * @param allowedProperties only columns in this set can be sorted — anything else is ignored
     */
    public static Pageable pageable(int page, int size, String sort, Set<String> allowedProperties) {
        int safePage = Math.max(page, 0);                               // negative pages → 0
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String property = sortProperty(sort, allowedProperties);
        if (property == null) {
            // Unknown or missing sort → return unsorted, never throw an error
            return PageRequest.of(safePage, safeSize);
        }
        return PageRequest.of(safePage, safeSize, Sort.by(sortDirection(sort), property));
    }

    // Returns the sort column if it is in the whitelist, otherwise null.
    private static String sortProperty(String sort, Set<String> allowedProperties) {
        if (sort == null || sort.isBlank()) return null;
        String property = sort.trim().split(",")[0].trim(); // "title,desc" → "title"
        return allowedProperties.contains(property) ? property : null;
    }

    // Returns DESC if the client sent "property,desc", otherwise ASC.
    private static Sort.Direction sortDirection(String sort) {
        String[] parts = sort.trim().split(",");
        return parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
    }
}
