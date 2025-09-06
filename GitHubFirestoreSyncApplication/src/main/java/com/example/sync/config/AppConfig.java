package com.example.sync.config;

import com.example.sync.client.GitHubClient;
import com.example.sync.service.FirestoreService;
import com.google.cloud.firestore.Firestore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Value("${github.token:}")
    private String githubToken;


    @Value("${firestore.collection:github_issues}")
    private String firestoreCollection;

    @Bean
    public GitHubClient gitHubClient() {
        return new GitHubClient(githubToken);
    }

    @Bean
    public FirestoreService firestoreService(Firestore firestore) {
        return new FirestoreService(firestore, firestoreCollection);
    }

}
