package com.example.pbw.controller;

import com.example.pbw.model.User;
import com.example.pbw.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties.Apiversion.Use;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller 
public class PageController {
    @Autowired 
    private UserRepository userRepository;

    @GetMapping("/explore")
    public String dashboardPengguna(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        if(currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", currentUser);
        return "explore";
    }
}
