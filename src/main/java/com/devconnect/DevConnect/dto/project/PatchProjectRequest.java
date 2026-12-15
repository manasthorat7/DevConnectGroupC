package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Partial update payload for Project. Only non-null fields are applied;
 * omitted or explicit null values leave existing values unchanged.
 */
public class PatchProjectRequest {

    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    private String projectDescription;

    private Long ownerId;

    private List<String> skills;

    private List<String> techStack;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String gitHubUrl;

    private List<Long> memberIds;

    public PatchProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
