package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {

    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;
    private final DsaRepository dsaRepository;
    private final StudentProfileRepository profileRepository;
    private final ReadinessService readinessService;

    public DashboardController(SkillRepository skillRepository,
                               ProjectRepository projectRepository,
                               DsaRepository dsaRepository,
                               StudentProfileRepository profileRepository,
                               ReadinessService readinessService) {
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
        this.dsaRepository = dsaRepository;
        this.profileRepository = profileRepository;
        this.readinessService = readinessService;
    }

    // ✅ MAIN DASHBOARD ("/")
    @GetMapping("/")
    public String dashboard(Model model, HttpSession session) {
        return loadDashboard(model, session);
    }

    // ✅ BACK BUTTON SUPPORT ("/dashboard")
    @GetMapping("/dashboard")
    public String dashboardPage(Model model, HttpSession session) {
        return loadDashboard(model, session);
    }

    // ✅ COMMON METHOD (BEST PRACTICE)
    private String loadDashboard(Model model, HttpSession session) {

        String username = (String) session.getAttribute("username");

        // ✅ FIX SESSION ISSUE
        if (username == null) {
            username = "testuser";   // temporary fix
            session.setAttribute("username", username);
        }

        // ✅ FETCH DATA
        long skillCount = skillRepository.countByUsername(username);
        long projectCount = projectRepository.countByUsername(username);
        long dsaCount = dsaRepository.countByUsername(username);

        StudentProfile profile = profileRepository.findByUsername(username);

        double cgpa = 0;
        int attendance = 0;

        if (profile != null) {
            cgpa = profile.getCgpa();
            attendance = profile.getAttendance();
        }

        // ✅ SAFE SCORE CALCULATION
        int score = 0;
        String status = "Keep Improving";
        String suggestion = "Add more skills";

        try {
            score = readinessService.calculateReadinessScore();
            status = readinessService.checkEligibility(score);
            suggestion = readinessService.analyzeGaps(skillCount, projectCount, dsaCount);
        } catch (Exception e) {
            // fallback if service fails
            score = (int)(skillCount * 10);
        }

        // ✅ SEND DATA TO HTML
        model.addAttribute("skillCount", skillCount);
        model.addAttribute("projectCount", projectCount);
        model.addAttribute("dsaCount", dsaCount);
        model.addAttribute("cgpa", cgpa);
        model.addAttribute("attendance", attendance);
        model.addAttribute("score", score);
        model.addAttribute("status", status);
        model.addAttribute("suggestion", suggestion);

        // ✅ CHAT SAFE
        model.addAttribute("userMessage", null);
        model.addAttribute("botResponse", null);

        return "dashboard";
    }
}