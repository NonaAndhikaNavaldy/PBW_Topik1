package com.example.pbw.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class UserController {

    @GetMapping("/profil")
    public String halamanProfil(Model model, Principal principal) {
        model.addAttribute("pageTitle", "Profil Pengguna - Bingkai Sunyi");
        return "profilPengguna";
    }
}