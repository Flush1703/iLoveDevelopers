package com.example.demo.service;

import com.example.demo.entity.Project;
import com.example.demo.entity.User;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public Project createProject(String name, String description, Principal principal){
        Project project = new Project();
        project.setDescription(description);
        project.setName(name);
        return projectRepository.save(project);   // .save restituisce un oggetto
    }

    //Aggiorno progetto
    public void updateProject(Long id, Project updated, Principal principal){
        Project project = getProjectToEdit(id, principal);
        project.setName(updated.getName());
        project.setDescription(updated.getDescription());
        projectRepository.save(project);
    }

    public Project getProjectToEdit(Long id, Principal principal){
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!project.getUser().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return project;
    }
    //Elimino progetto
    public void deleteProject(Long id, String username){
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(!existing.getUser().getUsername().equals(username)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        projectRepository.delete(existing);
    }

    public List<Project> getProjectsForUser(Principal principal){
        User user = userService.findUserForPrincipal(principal);
        return projectRepository.findByUser(user);
    }

    public List<Project> getAllProjects(){
        try {
            return projectRepository.findAllWithUser();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }


}
