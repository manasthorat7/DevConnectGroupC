package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class DevConnectMapper {

    public DeveloperResponse toDeveloperResponse(Developer developer) {
        if (developer == null) {
            return null;
        }

        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(extractSkillNames(developer.getSkills()));
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setGithubUrl(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public Developer toDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            return null;
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setPhoneNumber(normalizeBlankToNull(request.getPhoneNumber()));
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setYearsOfExperience(
                request.getYearsOfExperience() != null ? request.getYearsOfExperience().doubleValue() : null
        );
        return developer;
    }

    public void applyUpdate(Developer developer, UpdateDeveloperRequest request) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setPhoneNumber(normalizeBlankToNull(request.getPhoneNumber()));
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
    }

    public void applyPatch(Developer developer, PatchDeveloperRequest request) {
        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(normalizeBlankToNull(request.getPhoneNumber()));
        }
        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
    }

    public ProjectResponse toProjectResponse(Project project) {
        if (project == null) {
            return null;
        }

        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }
        response.setSkills(project.getSkills() != null ? new ArrayList<>(project.getSkills()) : new ArrayList<>());
        response.setTechStack(extractSkillNames(project.getTechStack()));
        response.setGitHubUrl(project.getGitHubUrl());
        response.setMemberIds(project.getMemberIds() != null ? new ArrayList<>(project.getMemberIds()) : new ArrayList<>());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    public Project toProject(CreateProjectRequest request, Developer owner) {
        if (request == null) {
            return null;
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectOwner(owner);
        project.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setMemberIds(request.getMemberIds() != null ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>());
        return project;
    }

    public void applyUpdate(Project project, UpdateProjectRequest request, Developer owner) {
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        if (owner != null) {
            project.setProjectOwner(owner);
        }
        project.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setMemberIds(request.getMemberIds() != null ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>());
    }

    public void applyPatch(Project project, PatchProjectRequest request, Developer owner) {
        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }
        if (owner != null) {
            project.setProjectOwner(owner);
        }
        if (request.getSkills() != null) {
            project.setSkills(new ArrayList<>(request.getSkills()));
        }
        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.getMemberIds() != null) {
            project.setMemberIds(new ArrayList<>(request.getMemberIds()));
        }
    }

    private static String normalizeBlankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static List<String> extractSkillNames(List<Skill> skills) {
        if (skills == null) {
            return new ArrayList<>();
        }
        return skills.stream()
                .filter(Objects::nonNull)
                .map(Skill::getName)
                .filter(Objects::nonNull)
                .toList();
    }
}
