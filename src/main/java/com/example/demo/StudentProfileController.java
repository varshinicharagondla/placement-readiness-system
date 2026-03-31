package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class StudentProfileController {

    private final StudentProfileRepository repository;

    public StudentProfileController(StudentProfileRepository repository) {
        this.repository = repository;
    }

    // Show form
    @GetMapping("/profile")
    public String showForm(Model model, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        StudentProfile existing = repository.findByUsername(username);

        if (existing != null) {
            model.addAttribute("profile", existing);
        } else {
            model.addAttribute("profile", new StudentProfile());
        }

        return "profile";
    }

    // Save profile
    @PostMapping("/profile")
    public String saveProfile(@ModelAttribute StudentProfile profile,
                              Model model,
                              HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        StudentProfile existing = repository.findByUsername(username);

        if (existing != null) {
            existing.setCgpa(profile.getCgpa());
            existing.setAttendance(profile.getAttendance());
            repository.save(existing);
        } else {
            profile.setUsername(username); // ✅ IMPORTANT
            repository.save(profile);
        }

        model.addAttribute("success", "Profile saved successfully!");
        model.addAttribute("profile", profile);

        return "profile";
    }

    // View profile (user-specific)
    @GetMapping("/profile/view")
    public String viewProfile(Model model, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        StudentProfile profile = repository.findByUsername(username);
        model.addAttribute("profile", profile);

        return "profile-view";
    }
}