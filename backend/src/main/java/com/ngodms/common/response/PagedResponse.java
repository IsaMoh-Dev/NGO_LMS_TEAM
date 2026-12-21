package com.ngodms.common.response;

import org.springframework.data.domain.Page;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Wrapper returned by every paginated list endpoint.
 *
 * Instead of Spring's raw Page object (which has lots of internal fields
 * the client doesn't need), we send this clean shape:
 *   { content: [...], page: 0, size: 20, totalElements: 150, totalPages: 8, hasNext: true }
 *
 * <T> is the item type — e.g. CourseResponse, UserResponse.
 */
@Getter
@Setter
public class PagedResponse<T> {

    private List<T> content;       // the items on the current page
    private int page;              // current page number (zero-based)
    private int size;              // how many items per page
    private long totalElements;    // total items across ALL pages
    private int totalPages;        // how many pages exist in total
    private boolean hasNext;       // true if there is a next page to fetch

    /** Helper: build a PagedResponse from a Spring Data Page object. */
    public static <T> PagedResponse<T> from(Page<T> page) {
        PagedResponse<T> resp = new PagedResponse<>();
        resp.setContent(page.getContent());
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalElements(page.getTotalElements());
        resp.setTotalPages(page.getTotalPages());
        resp.setHasNext(page.hasNext());
        return resp;
    }
}
