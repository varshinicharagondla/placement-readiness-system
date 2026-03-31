package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class ChatController {

    private final ReadinessService readinessService;
    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;
    private final DsaRepository dsaRepository;
    private final StudentProfileRepository profileRepository;

    public ChatController(ReadinessService readinessService,
                          SkillRepository skillRepository,
                          ProjectRepository projectRepository,
                          DsaRepository dsaRepository,
                          StudentProfileRepository profileRepository) {
        this.readinessService = readinessService;
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
        this.dsaRepository = dsaRepository;
        this.profileRepository = profileRepository;
    }

    @PostMapping("/chat")
    public String chat(@RequestParam("message") String message,
                       Model model,
                       HttpSession session) {

        String username = (String) session.getAttribute("username");

        // ✅ Protect if not logged in
        if (username == null) {
            return "redirect:/login";
        }

        String msg = message.toLowerCase();
        String response;

        // ✅ USER-SPECIFIC data
        long skills = skillRepository.countByUsername(username);
        long projects = projectRepository.countByUsername(username);
        long dsa = dsaRepository.countByUsername(username);

        StudentProfile profile = profileRepository.findByUsername(username);

        double cgpa = 0;
        int attendance = 0;

        if (profile != null) {
            cgpa = profile.getCgpa();
            attendance = profile.getAttendance();
        }

        int score = readinessService.calculateReadinessScore();

        // 🤖 Chatbot Logic
        if (msg.contains("score")) {
            response = "Your current readiness score is " + score + "%.";
        } 
        else if (msg.contains("skill")) {
            response = "You have " + skills + " skills. Try learning more!";
        } 
        else if (msg.contains("project")) {
            response = "You have completed " + projects + " projects.";
        } 
        else if (msg.contains("dsa")) {
            response = "You solved " + dsa + " DSA problems.";
        } 
        else if (msg.contains("cgpa")) {
            response = "Your CGPA is " + cgpa + ". Try to maintain above 8.";
        } 
        else if (msg.contains("attendance")) {
            response = "Your attendance is " + attendance + "%. Keep it above 75%.";
        } 
        else if (msg.contains("improve")) {
            response = readinessService.analyzeGaps(skills, projects, dsa);
        } 
        else if (msg.contains("interview")) {
            response = "Prepare DSA, projects, DBMS, OS, and practice mock interviews.";
        } 
        else if (msg.contains("hello") || msg.contains("hi")) {
            response = "Hello! 😊 I'm your placement assistant!";
        } 
        else {
            response = "Ask me about score, skills, projects, DSA, CGPA or improvement!";
        }

        // ✅ Chat messages
        model.addAttribute("userMessage", message);
        model.addAttribute("botResponse", response);

        // ✅ Dashboard data (refresh after chat)
        model.addAttribute("skillCount", skills);
        model.addAttribute("projectCount", projects);
        model.addAttribute("dsaCount", dsa);
        model.addAttribute("cgpa", cgpa);
        model.addAttribute("attendance", attendance);
        model.addAttribute("score", score);
        model.addAttribute("status", readinessService.checkEligibility(score));
        model.addAttribute("suggestion", readinessService.analyzeGaps(skills, projects, dsa));

        return "dashboard";
    }
}