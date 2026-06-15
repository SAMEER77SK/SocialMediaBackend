package com.example.social.media.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginationRequest {
    private int pageNumber;
    private int pageSize;
    private String sortBy;
    private String sortDir;
}
