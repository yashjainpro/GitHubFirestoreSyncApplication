package com.example.sync.client;

import com.example.sync.dto.IssueDto;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GitHubClientTest {

    static MockWebServer server;
    static GitHubClient client;

    @BeforeAll
    static void setup() throws Exception {
        server = new MockWebServer();
        server.start();
        client = new GitHubClient("", server.url("/").toString());
    }

    @AfterAll
    static void teardown() throws Exception {
        server.shutdown();
    }

    @Test
    void testFetchLatestIssues() throws Exception {
        String json = "[{\"id\":1,\"title\":\"Test issue\",\"state\":\"open\"," +
                "\"created_at\":\"2025-09-06T10:15:00Z\",\"html_url\":\"http://example.com\"}]";

        server.enqueue(new MockResponse().setBody(json).setResponseCode(200));

        List<IssueDto> issues = client.fetchLatestIssues("octocat", "Hello-World", 1);

        assertEquals(1, issues.size());
        IssueDto issue = issues.get(0);
        assertEquals(1L, issue.getId());
        assertEquals("Test issue", issue.getTitle());
        assertEquals("open", issue.getState());
        assertFalse(issue.isPullRequest());
    }
}
