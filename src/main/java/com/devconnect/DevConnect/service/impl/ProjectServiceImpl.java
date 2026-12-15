package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.mapper.DevConnectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DevConnectMapper mapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DevConnectMapper mapper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(mapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(mapper::toProjectResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkill(skill.trim()).stream()
                .map(mapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(mapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = resolveDeveloper(request.getOwnerId());
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(request.getProjectTitle(), owner.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project title already exists for this owner");
        }
        validateMemberIds(request.getMemberIds());

        Project project = mapper.toProject(request, owner);
        project.setTechStack(resolveSkills(request.getTechStack()));
        return mapper.toProjectResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        Developer owner = resolveDeveloper(request.getOwnerId());
        validateMemberIds(request.getMemberIds());

        mapper.applyUpdate(existing, request, owner);
        existing.setTechStack(resolveSkills(request.getTechStack()));
        return mapper.toProjectResponse(projectRepository.save(existing));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        Developer owner = request.getOwnerId() != null ? resolveDeveloper(request.getOwnerId()) : null;
        if (request.getMemberIds() != null) {
            validateMemberIds(request.getMemberIds());
        }

        mapper.applyPatch(existing, request, owner);
        if (request.getTechStack() != null) {
            existing.setTechStack(resolveSkills(request.getTechStack()));
        }
        return mapper.toProjectResponse(projectRepository.save(existing));
    }

    private Developer resolveDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void validateMemberIds(List<Long> memberIds) {
        if (memberIds == null) {
            return;
        }
        for (Long memberId : memberIds) {
            if (memberId == null || !developerRepository.existsById(memberId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Member developer not found: " + memberId);
            }
        }
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> uniqueNames = new LinkedHashSet<>();
        for (String name : skillNames) {
            if (name != null && !name.isBlank()) {
                uniqueNames.add(name.trim());
            }
        }
        List<Skill> resolved = new ArrayList<>();
        for (String name : uniqueNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> {
                        Skill created = new Skill();
                        created.setName(name);
                        return skillRepository.save(created);
                    });
            resolved.add(skill);
        }
        return resolved;
    }
}
