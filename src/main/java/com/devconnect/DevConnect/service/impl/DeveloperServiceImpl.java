package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.mapper.DevConnectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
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
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DevConnectMapper mapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DevConnectMapper mapper
    ) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(mapper::toDeveloperResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(mapper::toDeveloperResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(mapper::toDeveloperResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        ensureUniqueFields(null, request.getEmail(), request.getPhoneNumber());

        Developer developer = mapper.toDeveloper(request);
        if (request.getSkills() != null) {
            developer.setSkills(resolveSkills(request.getSkills()));
        }
        return mapper.toDeveloperResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        ensureUniqueFields(id, request.getEmail(), request.getPhoneNumber());

        mapper.applyUpdate(existing, request);
        existing.setSkills(resolveSkills(request.getSkills()));
        return mapper.toDeveloperResponse(developerRepository.save(existing));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        ensureUniqueFields(id, request.getEmail(), request.getPhoneNumber());

        mapper.applyPatch(existing, request);
        if (request.getSkills() != null) {
            existing.setSkills(resolveSkills(request.getSkills()));
        }
        return mapper.toDeveloperResponse(developerRepository.save(existing));
    }

    private void ensureUniqueFields(Long currentId, String email, String phoneNumber) {
        if (email != null) {
            developerRepository.findByEmail(email)
                    .filter(found -> !found.getId().equals(currentId))
                    .ifPresent(found -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
                    });
        }
        if (phoneNumber != null && !phoneNumber.isBlank()) {
            developerRepository.findByPhoneNumber(phoneNumber.trim())
                    .filter(found -> !found.getId().equals(currentId))
                    .ifPresent(found -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use");
                    });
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
