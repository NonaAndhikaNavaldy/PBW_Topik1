package com.example.pbw.controller;

import com.example.pbw.model.Photo;
import com.example.pbw.model.User;
import com.example.pbw.repository.PhotoRepository;
import com.example.pbw.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PageController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PhotoRepository photoRepository;

    public static class PhotoRequest {
        private Long id;
        private String title;
        private String imagePath;
        private List<String> tags;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getImagePath() {
            return imagePath;
        }

        public void setImagePath(String imagePath) {
            this.imagePath = imagePath;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }
    }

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
            Model model) {
        List<String> activeTags = new ArrayList<String>();
        if (tag != null) {
            for (int i = 0; i < tag.size(); i++) {
                String item = tag.get(i);
                if (item != null && !item.isBlank()) {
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
        model.addAttribute("allTags", photoRepository.findAllTagNames());
        return "explore";
    }

    @GetMapping("/profil")
    public String profilPengguna(HttpSession session, Model model) {
        // Ambil user dari session; jika belum login arahkan ke /login
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Ambil data user terbaru dari database agar nama/role selalu sinkron
        User userFromDb = userRepository.findById(currentUser.getIdUser()).orElse(currentUser);
        session.setAttribute("user", userFromDb);

        // Ambil daftar foto milik user yang sedang login
        List<Photo> userPhotos = photoRepository.findById(userFromDb.getIdUser());

        model.addAttribute("user", userFromDb);
        model.addAttribute("photos", userPhotos);
        model.addAttribute("allTags", photoRepository.findAllTagNames());
        return "profilPengguna";
    }

    @PostMapping("/api/profil/foto")
    @ResponseBody
    public ResponseEntity<?> simpanFotoProfil(@RequestBody PhotoRequest req, HttpSession session) {
        // Validasi sesi login pengguna
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("message", "Sesi login tidak ditemukan. Silakan login kembali.");
            return ResponseEntity.status(401).body(err);
        }

        // Validasi judul/deskripsi foto tidak boleh kosong
        if (req == null || req.getTitle() == null || req.getTitle().isBlank()) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("message", "Deskripsi gambar wajib diisi.");
            return ResponseEntity.badRequest().body(err);
        }

        String cleanTitle = req.getTitle().trim();
        List<String> cleanTags = new ArrayList<String>();
        if (req.getTags() != null) {
            for (int i = 0; i < req.getTags().size(); i++) {
                String t = req.getTags().get(i);
                if (t != null && !t.isBlank()) {
                    cleanTags.add(t.trim());
                }
            }
        }

        if (req.getId() != null) {
            // Mode ubah gambar milik pengguna yang sedang login
            String rawPath = req.getImagePath() != null ? req.getImagePath().trim() : null;
            boolean ok = photoRepository.updatePhoto(
                    req.getId(),
                    currentUser.getUsername(),
                    cleanTitle,
                    rawPath,
                    cleanTags
            );

            if (!ok) {
                Map<String, Object> err = new HashMap<String, Object>();
                err.put("message", "Gambar tidak ditemukan atau bukan milik akun Anda.");
                return ResponseEntity.status(403).body(err);
            }

            Map<String, Object> resp = new HashMap<String, Object>();
            resp.put("id", req.getId());
            resp.put("title", cleanTitle);
            resp.put("imagePath", rawPath);
            resp.put("tags", cleanTags);
            return ResponseEntity.ok(resp);
        } else {
            // Mode unggah gambar baru untuk authorUsername yang sedang login
            String imgPath = (req.getImagePath() != null && !req.getImagePath().isBlank())
                    ? req.getImagePath().trim()
                    : "/image/anders-jilden-cYrMQA7a3Wc-unsplash.jpg";

            Photo saved = photoRepository.savePhoto(
                    cleanTitle,
                    currentUser.getUsername(),
                    imgPath,
                    cleanTags
            );
            return ResponseEntity.ok(saved);
        }
    }

    @DeleteMapping("/api/profil/foto/{id}")
    @ResponseBody
    public ResponseEntity<?> hapusFotoProfil(@PathVariable("id") long id, HttpSession session) {
        // Pastikan pengguna sudah login sebelum menghapus foto
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("message", "Sesi login tidak ditemukan. Silakan login kembali.");
            return ResponseEntity.status(401).body(err);
        }

        // Hapus foto hanya jika milik username yang sedang login
        boolean deleted = photoRepository.deletePhoto(id, currentUser.getUsername());
        if (!deleted) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("message", "Gambar tidak ditemukan atau bukan milik akun Anda.");
            return ResponseEntity.status(404).body(err);
        }

        Map<String, Object> resp = new HashMap<String, Object>();
        resp.put("deleted", true);
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/admin/users")
    public String adminUsers(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return "redirect:/";
        }
        model.addAttribute("user", currentUser);
        model.addAttribute("users", userRepository.findAll());
        return "admin/pengguna";
    }

    @GetMapping("/detail-foto")
    public String detailFoto(@RequestParam long id, HttpSession session, Model model) {
        Photo photo = photoRepository.findPhotoById(id).orElse(null);
        if (photo == null) {
            return "redirect:/explore";
        }
        model.addAttribute("photo", photo);
        Object currentUser = session.getAttribute("user");
        if (currentUser != null) {
            model.addAttribute("user", currentUser);
        }
        return "detail-foto";
    }
}