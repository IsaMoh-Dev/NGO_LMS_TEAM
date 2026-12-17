package com.ngodms.common.response;

import org.springframework.data.domain.Page;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Envelope for paginated list endpoints, carried in ApiResponse.data. Lets clients
 * render page navigation without depending on Spring's Page serialization format.
 */
@Getter
@Setter
public class PagedResponse<T> {

    /** Content of the current page, already mapped to response DTOs. */
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean hasNext;

    /** Fills the envelope from a Spring Data page of already-mapped DTOs. */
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
