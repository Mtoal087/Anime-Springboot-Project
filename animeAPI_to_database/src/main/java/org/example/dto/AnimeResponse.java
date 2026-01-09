package org.example.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AnimeResponse {
    public List<Anime> data;
    public Pagination pagination;
}
