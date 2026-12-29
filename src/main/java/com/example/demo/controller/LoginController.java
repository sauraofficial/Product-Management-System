package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLogin(HttpSession session) {
        if (session.getAttribute("user") != null)
            return "redirect:/view";
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        HttpSession session, HttpServletRequest request, Model model) {
        // Lab practice only: fixed credentials as requested.
        if ("admin".equals(username) && "admin123".equals(password)) {
            request.changeSessionId();
            session.setAttribute("user", username);
            session.setMaxInactiveInterval(900);
            return "redirect:/view";
        }
        model.addAttribute("error", "Invalid username or password.");
        return "login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
