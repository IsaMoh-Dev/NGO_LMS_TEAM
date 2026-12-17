package com.ngodms.common.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Builds Pageable requests from controller parameters with a strict sort-property
 * whitelist, so clients cannot sort on arbitrary JPA entity paths. Every input is
 * sanitized: negative pages clamp to 0, oversized pages clamp to the maximum,
 * and an unknown or malformed "sort" value simply degrades to unsorted results
 * instead of failing the request.
 */
public final class Paging {

    /** Upper bound for client-requested page sizes; guards against unbounded queries. */
    public static final int MAX_PAGE_SIZE = 200;

    /** Default page size applied when a caller omits or zero-passes "size". */
    private static final int DEFAULT_PAGE_SIZE = 20;

    private Paging() {
    }

    public static Pageable pageable(int page, int size, String sort, Set<String> allowedProperties) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String property = sortProperty(sort, allowedProperties);
        if (property == null) {
            return PageRequest.of(safePage, safeSize);
        }
        return PageRequest.of(safePage, safeSize, Sort.by(sortDirection(sort), property));
    }

    /** Whitelisted sort column, or null when absent/unknown/malformed. */
    private static String sortProperty(String sort, Set<String> allowedProperties) {
        if (sort == null || sort.isBlank()) {
            return null;
        }
        String property = sort.trim().split(",")[0].trim();
        return allowedProperties.contains(property) ? property : null;
    }

    /** Direction suffix of "property,asc|desc"; ascending when omitted. */
    private static Sort.Direction sortDirection(String sort) {
        String[] parts = sort.trim().split(",");
        return parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
    }
}
