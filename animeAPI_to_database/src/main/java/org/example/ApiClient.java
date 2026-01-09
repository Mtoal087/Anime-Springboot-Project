package org.example;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final String TOP_ANIME_URL =
            "https://api.jikan.moe/v4/top/anime?type=ona";

    private static final String CHARACTERS_URL =
            "https://api.jikan.moe/v4/characters";

    public static String fetchTopAnime() throws Exception {
        return fetchTopAnime(1);
    }

    public static String fetchTopAnime(int page) throws Exception {
        return fetchTopAnime(page, 0);
    }

    private static String fetchTopAnime(int page, int retryCount) throws Exception {
        String url = TOP_ANIME_URL + "&page=" + page;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response =
                CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        // Handle rate limiting with retry logic
        if (response.statusCode() == 429) {
            if (retryCount >= 5) {
                throw new RuntimeException(
                        "API rate limit exceeded after " + retryCount + " retries. Please wait and try again later.");
            }
            
            // Check for Retry-After header, default to exponential backoff
            String retryAfter = response.headers().firstValue("Retry-After").orElse(null);
            long waitTime;
            if (retryAfter != null) {
                waitTime = Long.parseLong(retryAfter) * 1000; // Convert seconds to milliseconds
            } else {
                // Exponential backoff: 2^retryCount seconds
                waitTime = (long) Math.pow(2, retryCount) * 1000;
            }
            
            System.out.println("Rate limit hit (429). Waiting " + waitTime + "ms before retry " + (retryCount + 1) + "...");
            Thread.sleep(waitTime);
            return fetchTopAnime(page, retryCount + 1);
        }

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "API call failed: " + response.statusCode());
        }
        return response.body();
    }

    public static String fetchCharacters() throws Exception {
        return fetchCharacters(1);
    }

    public static String fetchCharacters(int page) throws Exception {
        return fetchCharacters(page, 0);
    }

    private static String fetchCharacters(int page, int retryCount) throws Exception {
        String url = CHARACTERS_URL + "?page=" + page;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response =
                CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        // Handle rate limiting with retry logic
        if (response.statusCode() == 429) {
            if (retryCount >= 5) {
                throw new RuntimeException(
                        "API rate limit exceeded after " + retryCount + " retries. Please wait and try again later.");
            }
            
            // Check for Retry-After header, default to exponential backoff
            String retryAfter = response.headers().firstValue("Retry-After").orElse(null);
            long waitTime;
            if (retryAfter != null) {
                waitTime = Long.parseLong(retryAfter) * 1000; // Convert seconds to milliseconds
            } else {
                // Exponential backoff: 2^retryCount seconds
                waitTime = (long) Math.pow(2, retryCount) * 1000;
            }
            
            System.out.println("Rate limit hit (429). Waiting " + waitTime + "ms before retry " + (retryCount + 1) + "...");
            Thread.sleep(waitTime);
            return fetchCharacters(page, retryCount + 1);
        }

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "API call failed: " + response.statusCode());
        }
        return response.body();
    }
}