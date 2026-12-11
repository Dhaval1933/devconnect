package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill, String name, int count);

    DeveloperResponse createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

    DeveloperResponse replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO);

    DeveloperResponse updateDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO);
}
