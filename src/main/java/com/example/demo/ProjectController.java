package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProjectController {

    private final ProjectRepository projectRepository;

    public ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @GetMapping("/projects")
    public String showProjects(Model model, HttpSession session) {

        String username = (String) session.getAttribute("username");

        // ✅ Prevent error if not logged in
        if (username == null) {
            return "redirect:/login";
        }

        model.addAttribute("project", new Project());
        model.addAttribute("projectList", projectRepository.findByUsername(username));

        return "projects";
    }

    @PostMapping("/projects")
    public String saveProject(@ModelAttribute Project project, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        project.setUsername(username); // ✅ FIXED
        projectRepository.save(project);

        return "redirect:/projects";
    }

    @GetMapping("/projects/delete/{id}")
    public String deleteProject(@PathVariable Long id, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        if (projectRepository.existsById(id)) {
            projectRepository.deleteById(id);
        }

        return "redirect:/projects";
    }
}