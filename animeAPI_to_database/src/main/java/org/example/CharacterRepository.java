package org.example;

import org.example.dto.Character;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.List;

public class CharacterRepository {

    private static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/anime_db",
                "matt",
                ""
        );
    }

    private static final String UPSERT_SQL = """
        INSERT INTO animeinput.characters (
            mal_id, name, name_kanji, nicknames, favorites, about, image_url, api_url
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT (mal_id) DO UPDATE SET
            name = EXCLUDED.name,
            name_kanji = EXCLUDED.name_kanji,
            nicknames = EXCLUDED.nicknames,
            favorites = EXCLUDED.favorites,
            about = EXCLUDED.about,
            image_url = EXCLUDED.image_url,
            api_url = EXCLUDED.api_url
        """;

    public static void saveAll(List<Character> characterList) throws Exception {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(UPSERT_SQL)) {

            for (Character c : characterList) {
                ps.setInt(1, c.mal_id);
                ps.setString(2, c.name);
                ps.setString(3, c.name_kanji);

                // Convert nicknames list to comma-separated string
                String nicknamesStr = null;
                if (c.nicknames != null && !c.nicknames.isEmpty()) {
                    nicknamesStr = String.join(", ", c.nicknames);
                }
                ps.setString(4, nicknamesStr);

                if (c.favorites == null) ps.setNull(5, java.sql.Types.INTEGER);
                else ps.setInt(5, c.favorites);

                ps.setString(6, c.about);

                String imageUrl = (c.images != null && c.images.jpg != null) ? c.images.jpg.image_url : null;
                ps.setString(7, imageUrl);

                ps.setString(8, c.url);

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }
}
