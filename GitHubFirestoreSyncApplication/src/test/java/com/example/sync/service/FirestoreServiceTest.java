package com.example.sync.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

class FirestoreServiceTest {

    Firestore firestore;
    FirestoreService service;
    CollectionReference collection;

    @BeforeEach
    void setup() {
        firestore = mock(Firestore.class);
        collection = mock(CollectionReference.class);

        when(firestore.collection(anyString())).thenReturn(collection);
        service = new FirestoreService(firestore, "github_issues");
    }

    @Test
    void testUpsertIssue() throws Exception {
        DocumentReference docRef = mock(DocumentReference.class);
        when(collection.document("123")).thenReturn(docRef);
        WriteResult writeResult = mock(WriteResult.class);
        when(docRef.set(anyMap())).thenReturn(mock(ApiFuture.class, invocation -> writeResult));

        Map<String,Object> map = new HashMap<>();
        map.put("id", 123);
        service.upsertIssue(123L, map);

        verify(docRef, times(1)).set(map);
    }
}
