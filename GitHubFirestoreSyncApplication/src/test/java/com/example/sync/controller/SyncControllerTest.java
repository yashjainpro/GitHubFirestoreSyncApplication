package com.example.sync.controller;

import com.example.sync.service.SyncService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyncControllerTest {

    @Mock
    private SyncService syncService;

    @InjectMocks
    private SyncController syncController;

    @Test
    void testSync() throws Exception {
        Mockito.when(syncService.syncIssues(anyString(), anyString(), anyInt(),anyString(),anyString()))
                .thenReturn(5);

        var response = syncController.sync("octocat", "Hello-World", 5,"test@example","test");
        assertEquals("Synced 5 issues from octocat/Hello-World", response.getBody());
    }
}
