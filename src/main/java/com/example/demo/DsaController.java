package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class DsaController {

    private final DsaRepository dsaRepository;

    public DsaController(DsaRepository dsaRepository) {
        this.dsaRepository = dsaRepository;
    }

    @GetMapping("/dsa")
    public String showDsa(Model model, HttpSession session) {

        String username = (String) session.getAttribute("username");

        // ✅ Prevent access without login
        if (username == null) {
            return "redirect:/login";
        }

        model.addAttribute("dsaTopic", new DsaTopic());
        model.addAttribute("dsaList", dsaRepository.findByUsername(username));

        return "dsa";
    }

    @PostMapping("/dsa")
    public String saveDsa(@ModelAttribute DsaTopic dsaTopic, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        dsaTopic.setUsername(username); // ✅ FIXED
        dsaRepository.save(dsaTopic);

        return "redirect:/dsa";
    }

    @GetMapping("/dsa/delete/{id}")
    public String deleteDsa(@PathVariable Long id, HttpSession session) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/login";
        }

        if (dsaRepository.existsById(id)) {
            dsaRepository.deleteById(id);
        }

        return "redirect:/dsa";
    }
}