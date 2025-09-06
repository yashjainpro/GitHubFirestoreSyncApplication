package com.example.sync.controller;

import com.example.sync.service.SyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping
    public ResponseEntity<String> sync(
            @RequestParam String owner,
            @RequestParam String repo,
            @RequestParam(defaultValue = "5") int topN,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String jiraProject
    ) {
        try {
            int synced = syncService.syncIssues(owner, repo, topN, user, jiraProject);
            return ResponseEntity.ok("Synced " + synced + " issues from " + owner + "/" + repo);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Sync failed: " + e.getMessage());
        }
    }
}
