package com.example.sync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueDto {
    @Setter
    private long id;
    @Setter
    private String title;

    @JsonProperty("created_at")
    private String createdAt;

    private String state;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("pull_request")
    private Object pullRequest;
    @Setter
    private String syncedByUser;
    @Setter
    private String jiraProjectKey;

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getCreatedAt() { return createdAt; }
    public String getState() { return state; }
    public String getHtmlUrl() { return htmlUrl; }
    public Object getPullRequest() { return pullRequest; }

    public boolean isPullRequest() {
        return pullRequest != null;
    }

    public Map<String,Object> toFirestoreMap() {
        Map<String,Object> m = new HashMap<>();
        m.put("id", id);
        m.put("title", title);
        m.put("created_at", createdAt);
        m.put("state", state);
        m.put("html_url", htmlUrl);
        if (syncedByUser != null) m.put("synced_by_user", syncedByUser);
        if (jiraProjectKey != null) m.put("jira_project", jiraProjectKey);
        return m;
    }

    @Override
    public String toString() {
        return "IssueDto{" + "id=" + id + ", title='" + title + '\'' + '}';
    }
}
