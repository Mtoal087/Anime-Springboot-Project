package org.example.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Pagination {
    public int last_visible_page;
    public boolean has_next_page;
    public int current_page;
}
