package com.example.sync.service;

import com.google.api.gax.rpc.*;
import com.google.cloud.firestore.*;
import com.example.sync.util.RetryUtil;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class FirestoreService {

    private final Firestore db;
    private final String collectionName;

    public FirestoreService(Firestore firestore, String collectionName) {
        this.db = firestore;
        this.collectionName = (collectionName == null || collectionName.isBlank())
                ? "github_issues"
                : collectionName;
    }

    public void upsertIssue(long issueId, Map<String, Object> data) throws Exception {
        String docId = String.valueOf(issueId);
        DocumentReference ref = db.collection(collectionName).document(docId);

        RetryUtil.withExponentialBackoff(
                () -> {
                    ref.set(data).get(); // full replace
                    return null;
                },
                5, 500, 8000,
                retryableFirestore()
        );
    }

    public boolean exists(long issueId) throws Exception {
        String docId = String.valueOf(issueId);
        DocumentReference ref = db.collection(collectionName).document(docId);

        return RetryUtil.withExponentialBackoff(
                () -> ref.get().get().exists(),
                3, 300, 4000,
                retryableFirestore()
        );
    }

    private Predicate<Exception> retryableFirestore() {
        return ex -> ex instanceof AbortedException ||
                ex instanceof DeadlineExceededException ||
                ex instanceof ResourceExhaustedException ||
                ex instanceof InternalException ||
                ex instanceof IOException ||
                (ex.getCause() instanceof IOException);
    }

}
