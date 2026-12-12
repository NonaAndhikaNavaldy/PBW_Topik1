package com.example.pbw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.pbw.dto.RegisterDto;
import com.example.pbw.model.User;
import com.example.pbw.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller 
public class AuthController {
    @Autowired 
    private UserService userService;

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if(session.getAttribute("user") != null) {
            return "redirect:/explore";
        }
        model.addAttribute("pengguna", new RegisterDto());
        return "Register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("pengguna") RegisterDto dto, BindingResult bindingResult,
                           RedirectAttributes redirectAttributes,
                           Model model) {

        if(dto.getPassword() != null && !dto.getPassword().equals(dto.getConfirmpassword())) {
            bindingResult.rejectValue("confirmpassword", "error.pengguna", "Konfirmasi password tidak cocok");
        }

        if(bindingResult.hasErrors()) {
            return "Register";
        }

        boolean isSuccess = userService.register(dto);
        if(isSuccess) {
            redirectAttributes.addAttribute("registered", "true");
            return "redirect:/login";
        } else {
            model.addAttribute("error", "username sudah digunakan");
            return "Register";
        }
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if(currentUser != null) {
            if("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                return "redirect:/admin/pengguna";
            } else {
                return "redirect:/explore";
            }
        }
        return "Login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
    User user = userService.login(username, password);
        if(user != null) {
            session.setAttribute("user", user);
            if("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin/pengguna";
            }
            return "redirect:/explore";
        } else {
            redirectAttributes.addAttribute("status", "failed");
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
