package org.example.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CharacterResponse {
    public List<Character> data;
    public Pagination pagination;
}
