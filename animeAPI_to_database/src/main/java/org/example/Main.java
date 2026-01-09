package org.example;

import org.example.dto.AnimeResponse;
import org.example.dto.CharacterResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    // Rate limiter: 2.5 requests/second to stay safely under the 3 req/sec limit
    private static final RateLimiter rateLimiter = new RateLimiter(2.5);
    
    // Thread pool for parallel processing
    private static final int THREAD_POOL_SIZE = 5;
    private static final ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

    public static void main(String[] args) {
        try {
            fetchAndSaveAnime();
            System.out.println("\nWaiting 2 seconds before starting characters...\n");
            Thread.sleep(2000);
            fetchAndSaveCharacters();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }
    }

    private static void fetchAndSaveAnime() throws Exception {
        System.out.println("=== Fetching Anime ===");
        
        // First, get page 1 to determine total pages
        rateLimiter.acquire();
        String firstPageJson = ApiClient.fetchTopAnime(1);
        AnimeResponse firstPage = Parser.parse(firstPageJson);
        
        if (firstPage.pagination == null) {
            System.out.println("Error: Could not determine pagination info");
            return;
        }
        
        int totalPages = firstPage.pagination.last_visible_page;
        System.out.println("Total pages to fetch: " + totalPages);
        
        // Process first page
        if (firstPage.data != null && !firstPage.data.isEmpty()) {
            AnimeRepository.saveAll(firstPage.data);
            System.out.println("Saved page 1 with " + firstPage.data.size() + " anime rows.");
        }
        
        // Process remaining pages in parallel batches
        AtomicInteger totalSaved = new AtomicInteger(firstPage.data != null ? firstPage.data.size() : 0);
        List<Future<?>> futures = new ArrayList<>();
        
        for (int page = 2; page <= totalPages; page++) {
            final int currentPage = page;
            
            Future<?> future = executor.submit(() -> {
                try {
                    rateLimiter.acquire();
                    String json = ApiClient.fetchTopAnime(currentPage);
                    AnimeResponse parsed = Parser.parse(json);
                    
                    if (parsed.data != null && !parsed.data.isEmpty()) {
                        AnimeRepository.saveAll(parsed.data);
                        int saved = totalSaved.addAndGet(parsed.data.size());
                        System.out.println("Saved page " + currentPage + " with " + parsed.data.size() + " anime rows. (Total: " + saved + ")");
                    }
                } catch (Exception e) {
                    System.err.println("Error processing page " + currentPage + ": " + e.getMessage());
                    e.printStackTrace();
                }
            });
            
            futures.add(future);
        }
        
        // Wait for all tasks to complete
        System.out.println("Waiting for all pages to complete...");
        for (Future<?> future : futures) {
            future.get(); // Wait for completion, rethrow exceptions
        }
        
        System.out.println("\n=== Anime Fetch Complete ===");
        System.out.println("Total saved: " + totalSaved.get() + " anime rows.\n");
    }

    private static void fetchAndSaveCharacters() throws Exception {
        System.out.println("=== Fetching Characters ===");
        
        // First, get page 1 to determine total pages
        rateLimiter.acquire();
        String firstPageJson = ApiClient.fetchCharacters(1);
        CharacterResponse firstPage = Parser.parseCharacters(firstPageJson);
        
        if (firstPage.pagination == null) {
            System.out.println("Error: Could not determine pagination info");
            return;
        }
        
        int totalPages = firstPage.pagination.last_visible_page;
        System.out.println("Total pages to fetch: " + totalPages);
        
        // Process first page
        if (firstPage.data != null && !firstPage.data.isEmpty()) {
            CharacterRepository.saveAll(firstPage.data);
            System.out.println("Saved page 1 with " + firstPage.data.size() + " character rows.");
        }
        
        // Process remaining pages in parallel batches
        AtomicInteger totalSaved = new AtomicInteger(firstPage.data != null ? firstPage.data.size() : 0);
        List<Future<?>> futures = new ArrayList<>();
        
        for (int page = 2; page <= totalPages; page++) {
            final int currentPage = page;
            
            Future<?> future = executor.submit(() -> {
                try {
                    rateLimiter.acquire();
                    String json = ApiClient.fetchCharacters(currentPage);
                    CharacterResponse parsed = Parser.parseCharacters(json);
                    
                    if (parsed.data != null && !parsed.data.isEmpty()) {
                        CharacterRepository.saveAll(parsed.data);
                        int saved = totalSaved.addAndGet(parsed.data.size());
                        if (currentPage % 100 == 0 || saved % 1000 == 0) {
                            System.out.println("Saved page " + currentPage + " with " + parsed.data.size() + " character rows. (Total: " + saved + ")");
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error processing page " + currentPage + ": " + e.getMessage());
                    e.printStackTrace();
                }
            });
            
            futures.add(future);
        }
        
        // Wait for all tasks to complete
        System.out.println("Waiting for all pages to complete...");
        for (Future<?> future : futures) {
            future.get(); // Wait for completion, rethrow exceptions
        }
        
        System.out.println("\n=== Characters Fetch Complete ===");
        System.out.println("Total saved: " + totalSaved.get() + " character rows.");
    }
}
