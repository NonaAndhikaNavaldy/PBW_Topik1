package com.example.pbw.controller;

import com.example.pbw.Model.Photo;
import com.example.pbw.model.User;
import com.example.pbw.Repository.PhotoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class PageController {

    @Autowired
    private PhotoRepository photoRepository;

    @GetMapping("/")
    public String beranda(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            model.addAttribute("user", currentUser);
        }
        return "Beranda";
    }

    @GetMapping("/explore")
    public String explore(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) List<String> tag,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "terbaru") String sort,
            HttpSession session,
            Model model
    ) {
        List<String> activeTags = new ArrayList<String>();
        if(tag != null){
            for(int i = 0; i < tag.size(); i++){
                String item = tag.get(i);
                if(item != null && !item.isBlank()){
                    activeTags.add(item.trim());
                }
            }
        }
        
        int pageSize = 6;
        int requestedPage = page;
        if (requestedPage < 1) {
            requestedPage = 1;
        }

        int totalItems = photoRepository.countPhotos(tag, keyword);
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        if (totalPages < 1) {
            totalPages = 1;
        }

        int currentPage = requestedPage;
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int offset = (currentPage - 1) * pageSize;
        List<Photo> photos = photoRepository.findPhotosPage(tag, keyword, sort, pageSize, offset);

        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            model.addAttribute("user", currentUser);
        }

        model.addAttribute("photos", photos);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("tag", tag);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        return "explore";
    }
}