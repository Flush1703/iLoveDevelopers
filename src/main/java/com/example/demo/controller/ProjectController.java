package com.example.demo.controller;

import com.example.demo.entity.Project;
import com.example.demo.entity.User;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ProjectService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.Banner;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
public class ProjectController {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @PostMapping("/projects")
    public String createProject(@RequestParam String name,
                                @RequestParam String description,
                                Principal principal) {
        projectService.createProject(name, description, principal);
        return "redirect:/home";
    }

    //Questo metodo serve per listare i progetti dell'utente loggato
    @GetMapping("/projects")
    public String listProjects(Model model, Principal principal) {
        List<Project> projects = projectService.getProjectsForUser(principal);
        model.addAttribute("projects", projects);
        return "projects";
    }

    //Questo metodo serve per listare tutti i progetti presenti
    @GetMapping("/projects/all")
    public String viewAllProjects(Model model) {
        model.addAttribute("projects", projectService.getAllProjects());
        return "all-projects";
    }

    @GetMapping("/projects/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("project", projectService.getProjectToEdit(id, principal));
        return "edit-project";
    }

    @PostMapping("/projects/edit/{id}")
    public String updateProject(@PathVariable Long id, @ModelAttribute Project updatedProject, Principal principal) {
        projectService.updateProject(id, updatedProject, principal);
        return "redirect:/projects/my";
    }

    @GetMapping("/my-projects")
    public String showMyProjects(Principal principal, Model model){
        Optional<User> optionalUser = userRepository.findByUsernameFetchProjects(principal.getName());
        if (optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("Utente non trovato");
        }

        User user = optionalUser.get(); // Estrai l'oggetto
        model.addAttribute("user", user); // Passa direttamente l'oggetto User
        model.addAttribute("projects", user.getProjects()); // O carica separatamente

        return "my-projects";
    }
}