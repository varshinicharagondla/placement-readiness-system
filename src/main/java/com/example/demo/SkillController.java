package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
public class SkillController {

    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @GetMapping("/skills")
    public String showSkills(Model model, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            username = "testuser"; // temp fix
            session.setAttribute("username", username);
        }

        model.addAttribute("skill", new Skill());
        model.addAttribute("skillList", skillRepository.findByUsername(username));

        return "skills";
    }

    @PostMapping("/skills")
    public String saveSkill(@ModelAttribute Skill skill, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            username = "testuser";
        }

        skill.setUsername(username);
        skillRepository.save(skill);

        return "redirect:/skills";
    }

    @GetMapping("/skills/delete/{id}")
    public String deleteSkill(@PathVariable Long id) {

        skillRepository.deleteById(id);

        return "redirect:/skills";
    }
}