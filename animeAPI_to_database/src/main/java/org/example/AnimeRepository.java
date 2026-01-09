package org.example;

import org.example.dto.Anime;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.List;

public class AnimeRepository {

    private static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/anime_db",
                "matt",
                ""
        );
    }

    private static final String UPSERT_SQL = """
        INSERT INTO animeinput.anime (
            mal_id, title, title_english, type, source, episodes, status,
            score, rank, popularity, members, favorites, synopsis, image_url, api_url
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT (mal_id) DO UPDATE SET
            title = EXCLUDED.title,
            title_english = EXCLUDED.title_english,
            type = EXCLUDED.type,
            source = EXCLUDED.source,
            episodes = EXCLUDED.episodes,
            status = EXCLUDED.status,
            score = EXCLUDED.score,
            rank = EXCLUDED.rank,
            popularity = EXCLUDED.popularity,
            members = EXCLUDED.members,
            favorites = EXCLUDED.favorites,
            synopsis = EXCLUDED.synopsis,
            image_url = EXCLUDED.image_url,
            api_url = EXCLUDED.api_url
""";

    public static void saveAll(List<Anime> animeList) throws Exception {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(UPSERT_SQL)) {

            for (Anime a : animeList) {
                ps.setInt(1, a.mal_id);
                ps.setString(2, a.title);
                ps.setString(3, a.title_english);
                ps.setString(4, a.type);
                ps.setString(5, a.source);

                if (a.episodes == null) ps.setNull(6, java.sql.Types.INTEGER);
                else ps.setInt(6, a.episodes);

                ps.setString(7, a.status);

                if (a.score == null) ps.setNull(8, java.sql.Types.NUMERIC);
                else ps.setDouble(8, a.score);

                if (a.rank == null) ps.setNull(9, java.sql.Types.INTEGER);
                else ps.setInt(9, a.rank);

                if (a.popularity == null) ps.setNull(10, java.sql.Types.INTEGER);
                else ps.setInt(10, a.popularity);

                if (a.members == null) ps.setNull(11, java.sql.Types.INTEGER);
                else ps.setInt(11, a.members);

                if (a.favorites == null) ps.setNull(12, java.sql.Types.INTEGER);
                else ps.setInt(12, a.favorites);

                ps.setString(13, a.synopsis);

                String imageUrl = (a.images != null && a.images.jpg != null) ? a.images.jpg.image_url : null;
                ps.setString(14, imageUrl);

                ps.setString(15, a.url);

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }
}
