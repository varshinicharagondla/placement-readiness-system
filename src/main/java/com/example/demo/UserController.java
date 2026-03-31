package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // API (for Postman)
    @GetMapping("/api/users")
    @ResponseBody
    public java.util.List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Show all users in browser
    @GetMapping("/users")
    public String showUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "users";
    }

    // Signup page
    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    // Handle signup
    @PostMapping("/signup")
    public String signup(@ModelAttribute User user, Model model) {

        if (userRepository.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error", "Username already exists");
            return "signup";
        }

        userRepository.save(user);
        return "redirect:/login";
    }

    // Login page
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    // Handle login
    @PostMapping("/login")
    public String login(@ModelAttribute User user, Model model, HttpSession session) {

        User u = userRepository.findByUsername(user.getUsername());

        if (u != null && u.getPassword().equals(user.getPassword())) {
            session.setAttribute("username", u.getUsername()); // ✅ STORE USER
            return "redirect:/?loginSuccess";
        }

        model.addAttribute("error","Invalid Login");
        return "login";
    }

    // ✅ LOGOUT (NEW - IMPORTANT)
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // clear session
        return "redirect:/login";
    }
}