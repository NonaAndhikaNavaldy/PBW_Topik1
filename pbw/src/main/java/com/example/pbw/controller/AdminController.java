package com.example.pbw.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.pbw.model.User;
import com.example.pbw.Repository.AdminRepository;
import com.example.pbw.dto.TagAdminDto;
import com.example.pbw.dto.TagStatistikDto;
import com.example.pbw.dto.UserAdminDto;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminRepository adminRepo;
    private static final int PAGE_SIZE = 5;

    @Autowired
    public AdminController(AdminRepository adminRepo) {
        this.adminRepo = adminRepo;
    }

    
    private boolean bukanAdmin(HttpSession session) {
        User currentUser = (User) session.getAttribute("user");

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return true;
        }
        return false;
    }

    
    @GetMapping("/users")
    public String redirectUsers() {
        return "redirect:/admin/pengguna";
    }

    



    @GetMapping("/pengguna")
    public String pengguna(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "username_ascending") String sort,
            @RequestParam(defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        if (bukanAdmin(session)) {
            return "redirect:/login";
        }

        int totalData = adminRepo.countUsers(keyword);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalData / PAGE_SIZE));
        int currentPage = Math.min(Math.max(1, page), totalPages);
        int offset = (currentPage - 1) * PAGE_SIZE;

        List<UserAdminDto> daftarPengguna = adminRepo.findUsers(keyword, sort, PAGE_SIZE, offset);

        int startRow = 0;
        if (totalData > 0) {
            startRow = offset + 1;
        }
        int endRow = Math.min(offset + PAGE_SIZE, totalData);

        model.addAttribute("daftarPengguna", daftarPengguna);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalData", totalData);
        model.addAttribute("startRow", startRow);
        model.addAttribute("endRow", endRow);

        return "admin/pengguna";
    }

    @PostMapping("/pengguna/hapus")
    public String hapusPengguna(@RequestParam long userId, HttpSession session) {
        if (bukanAdmin(session)) {
            return "redirect:/login";
        }

        adminRepo.deleteUser(userId);
        return "redirect:/admin/pengguna";
    }





    @GetMapping("/tag")
    public String halamanTag(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "nama_ascending") String sort,
            @RequestParam(defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        if (bukanAdmin(session)) {
            return "redirect:/login";
        }

        int totalData = adminRepo.countTags(keyword);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalData / PAGE_SIZE));
        int currentPage = Math.min(Math.max(1, page), totalPages);
        int offset = (currentPage - 1) * PAGE_SIZE;

        List<TagAdminDto> daftarTag = adminRepo.findTags(keyword, sort, PAGE_SIZE, offset);

        int startRow = 0;
        if (totalData > 0) {
            startRow = offset + 1;
        }
        int endRow = Math.min(offset + PAGE_SIZE, totalData);

        model.addAttribute("daftarTag", daftarTag);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalData", totalData);
        model.addAttribute("startRow", startRow);
        model.addAttribute("endRow", endRow);

        return "admin/tag";
    }

    @PostMapping("/tag/tambah")
    public String tambahTag(
            @RequestParam String namaTag,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (bukanAdmin(session)) {
            return "redirect:/login";
        }

        String bersih = namaTag.trim().toLowerCase();

        if (bersih.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorTag", "Nama tag tidak boleh kosong.");
        } else if (bersih.length() > 50) {
            redirectAttributes.addFlashAttribute("errorTag", "Nama tag maksimal 50 karakter.");
        } else if (adminRepo.isTagExists(bersih)) {
            redirectAttributes.addFlashAttribute("errorTag", "Tag '" + bersih + "' sudah terdaftar.");
        } else {
            adminRepo.insertTag(bersih);
        }

        return "redirect:/admin/tag";
    }

    @PostMapping("/tag/hapus")
    public String hapusTag(@RequestParam int tagId, HttpSession session) {
        if (bukanAdmin(session)) {
            return "redirect:/login";
        }

        adminRepo.deleteTag(tagId);
        return "redirect:/admin/tag";
    }

    



    @GetMapping("/statistik")
    public String halamanStatistik(HttpSession session, Model model) {
        if (bukanAdmin(session)) {
            return "redirect:/login";
        }

        int totalPengguna = adminRepo.countUsers("");
        int totalGambar = adminRepo.countAllImages();
        int totalTag = adminRepo.countTags("");
        List<TagStatistikDto> daftarStatistik = adminRepo.getTagStatistik(totalGambar);

        TagStatistikDto tagFavorit = null;
        if (!daftarStatistik.isEmpty() && daftarStatistik.get(0).getJumlahGambar() > 0) {
            tagFavorit = daftarStatistik.get(0);
        }

        model.addAttribute("totalPengguna", totalPengguna);
        model.addAttribute("totalGambar", totalGambar);
        model.addAttribute("totalTag", totalTag);
        model.addAttribute("daftarStatistik", daftarStatistik);
        model.addAttribute("tagFavorit", tagFavorit);

        return "admin/statistik";
    }
}