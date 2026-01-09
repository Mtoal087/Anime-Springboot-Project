package org.example.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Character {
    public int mal_id;
    public String url;
    public Images images;
    public String name;
    public String name_kanji;
    public List<String> nicknames;
    public Integer favorites;
    public String about;
}
