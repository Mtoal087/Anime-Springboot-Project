package org.example;
import org.example.dto.AnimeResponse;
import org.example.dto.CharacterResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

public class Parser {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static AnimeResponse parse(String json) throws Exception {
        return mapper.readValue(json, AnimeResponse.class);
    }

    public static CharacterResponse parseCharacters(String json) throws Exception {
        return mapper.readValue(json, CharacterResponse.class);
    }
}
