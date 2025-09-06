package com.example.sync.service;

import com.example.sync.client.GitHubClient;
import com.example.sync.dto.IssueDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class SyncServiceTest {

    GitHubClient gitHubClient;
    FirestoreService firestoreService;
    SyncService syncService;

    @BeforeEach
    void setup() {
        gitHubClient = mock(GitHubClient.class);
        firestoreService = mock(FirestoreService.class);
        syncService = new SyncService(gitHubClient, firestoreService);
    }

    @Test
    void testSyncIssues() throws Exception {
        IssueDto issue = new IssueDto();
        issue.setId(1L);
        issue.setTitle("Test Issue");
        when(gitHubClient.fetchLatestIssues(anyString(), anyString(), anyInt()))
                .thenReturn(List.of(issue));

        int synced = syncService.syncIssues("octocat", "Hello-World", 1,"test@example.com","test_proj");

        verify(firestoreService, times(1)).upsertIssue(eq(1L), anyMap());
        assert(synced == 1);
    }
}
