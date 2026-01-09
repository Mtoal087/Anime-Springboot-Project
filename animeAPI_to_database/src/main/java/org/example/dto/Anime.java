package org.example.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)

public class Anime {
    public int mal_id;
    public String url;

    public Images images;

    public String title;
    public String title_english;
    public String type;
    public String source;
    public Integer episodes;
    public String status;

    public Double score;
    public Integer rank;
    public Integer popularity;
    public Integer members;
    public Integer favorites;

    public String synopsis;

}