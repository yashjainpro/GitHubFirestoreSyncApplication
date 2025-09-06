package com.example.sync.service;

import com.example.sync.client.GitHubClient;
import com.example.sync.dto.IssueDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncService.class);

    private final GitHubClient gitHubClient;
    private final FirestoreService firestoreService;

    public SyncService(GitHubClient gitHubClient, FirestoreService firestoreService) {
        this.gitHubClient = gitHubClient;
        this.firestoreService = firestoreService;
    }

    public int syncIssues(String owner, String repo, int topN,String user, String jiraProject) throws Exception {
        log.info("Starting sync for {}/{} topN={}", owner, repo, topN);
        List<IssueDto> issues = gitHubClient.fetchLatestIssues(owner, repo, topN);

        int count = 0;
        for (IssueDto issue : issues) {
            try {
                if (user != null) issue.setSyncedByUser(user);
                if (jiraProject != null) issue.setJiraProjectKey(jiraProject);
                firestoreService.upsertIssue(issue.getId(), issue.toFirestoreMap());
                count++;
                log.info("Upserted issue id={} title={}", issue.getId(), safe(issue.getTitle()));
            } catch (Exception e) {
                log.error("Failed to upsert issue id={}: {}", issue.getId(), e.getMessage(), e);
            }
        }
        log.info("Sync complete for {}/{}. upserted={}", owner, repo, count);
        return count;
    }

    private String safe(String s) {
        return s == null ? "" : s.replaceAll("\\s+", " ").trim();
    }
}
