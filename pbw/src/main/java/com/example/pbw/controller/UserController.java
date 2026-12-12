package com.example.pbw.controller;

import com.example.pbw.model.Photo;
import com.example.pbw.model.User;
import com.example.pbw.repository.PhotoRepository;
import com.example.pbw.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class UserController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PhotoRepository photoRepository;

    // @GetMapping("/profil")
    // public String profilPengguna(HttpSession session, Model model) {
    //     User currentUser = (User) session.getAttribute("user");
    //     if (currentUser == null) {
    //         return "redirect:/login";
    //     }

    //     User userFromDb = userRepository.findById(currentUser.getIdUser()).orElse(currentUser);
    //     session.setAttribute("user", userFromDb);

    //     List<Photo> userPhotos = photoRepository.findById(userFromDb.getIdUser());

    //     model.addAttribute("user", userFromDb);
    //     model.addAttribute("photos", userPhotos);
    //     return "profilPengguna";
    // }
}