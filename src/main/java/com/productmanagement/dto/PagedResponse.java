package com.productmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Paginated response envelope")
public class PagedResponse<T> {

    @Schema(description = "Items on the current page")
    private List<T> content;

    @Schema(example = "1", description = "Current page number (1-based)")
    private int page;

    @Schema(example = "10", description = "Maximum items per page")
    private int pageSize;

    @Schema(example = "42", description = "Total number of items matching the query")
    private long totalElements;

    @Schema(example = "5", description = "Total number of pages")
    private int totalPages;

    @Schema(example = "false", description = "Whether this is the last page")
    private boolean last;
}
