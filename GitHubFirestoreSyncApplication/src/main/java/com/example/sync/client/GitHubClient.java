package com.example.sync.client;

import com.example.sync.dto.IssueDto;
import com.example.sync.util.RetryUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class GitHubClient {

    //private static final String BASE = "https://api.github.com";
    private final OkHttpClient http;
    private final ObjectMapper mapper;
    private final String token;
    private final String baseUrl;

    public GitHubClient(String token) {
        this.http = new OkHttpClient();
        this.mapper = new ObjectMapper();
        this.token = token == null ? "" : token.trim();
        this.baseUrl="https://api.github.com";
    }
    // Extra constructor for tests
    GitHubClient(String token, String baseUrl) {
        this.http = new OkHttpClient();
        this.mapper = new ObjectMapper();
        this.token = token == null ? "" : token.trim();
        this.baseUrl = baseUrl;
    }
    /**
     * Fetch the topN most recent issues excluding PRs.
     */
    public List<IssueDto> fetchLatestIssues(String owner, String repo, int topN) throws Exception {
        int perPage = Math.min(100, Math.max(1, topN));
        List<IssueDto> collected = new ArrayList<>();
        int page = 1;

        while (collected.size() < topN) {
            HttpUrl url = HttpUrl.parse(baseUrl  + "/repos/" + owner + "/" + repo + "/issues")
                    .newBuilder()
                    .addQueryParameter("state", "all")
                    .addQueryParameter("sort", "created")
                    .addQueryParameter("direction", "desc")
                    .addQueryParameter("per_page", String.valueOf(perPage))
                    .addQueryParameter("page", String.valueOf(page))
                    .build();

            Request.Builder rb = new Request.Builder()
                    .url(url)
                    .header("Accept", "application/vnd.github+json");

            if (!token.isBlank()) {
                rb.header("Authorization", "Bearer " + token);
            }

            Request request = rb.build();

            Response response = RetryUtil.withExponentialBackoff(
                    () -> http.newCall(request).execute(),
                    5, 1000, 16_000,
                    retryOnGitHub()
            );

            try (response) {
                if (!response.isSuccessful()) {
                    throw new IOException("GitHub API error code=" + response.code() + " msg=" + response.message());
                }
                String body = response.body().string();
                List<IssueDto> pageItems = mapper.readValue(body, new TypeReference<List<IssueDto>>() {});
                if (pageItems.isEmpty()) break;
                for (IssueDto it : pageItems) {
                    if (!it.isPullRequest()) {
                        collected.add(it);
                    }
                    if (collected.size() >= topN) break;
                }
            }
            page++;
        }
        return collected;
    }

    private Predicate<Exception> retryOnGitHub() {
        return ex -> {
            if (ex instanceof IOException) return true;
            String msg = ex.getMessage() == null ? "" : ex.getMessage();
            return msg.contains("502") || msg.contains("503") || msg.contains("504");
        };
    }
}
