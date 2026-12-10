package com.example.pbw.controller;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.pbw.model.Picture;
import com.example.pbw.service.PictureService;

// @Controller
public class PictureController {
	private static final int PAGE_SIZE = 9;
	private static final List<String> AVAILABLE_TAGS = List.of("sunset", "vacation", "nature", "travel", "city", "food", "portrait", "daily");

	private final PictureService pictureService;

	public PictureController(PictureService pictureService) {
		this.pictureService = pictureService;
	}

	@GetMapping("/")
	public String home() {
		return "redirect:/explore";
	}

	@GetMapping("/explore")
	public String explore(@RequestParam(defaultValue = "") String description,
			@RequestParam(defaultValue = "") String tags,
			@RequestParam(defaultValue = "0") int page,
			HttpSession session,
			Model model) {
		List<Picture> matches = pictureService.findPictures(description, tags);
		int pageCount = Math.max(1, (int) Math.ceil((double) matches.size() / PAGE_SIZE));
		int currentPage = Math.max(0, Math.min(page, pageCount - 1));
		int start = currentPage * PAGE_SIZE;

		model.addAttribute("pictures", matches.subList(start, Math.min(start + PAGE_SIZE, matches.size())));
		model.addAttribute("description", description);
		model.addAttribute("tags", tags);
		model.addAttribute("page", currentPage);
		model.addAttribute("pageCount", pageCount);
		model.addAttribute("availableTags", AVAILABLE_TAGS);
		model.addAttribute("sessionId", session.getId());
		return "explore";
	}

	@PostMapping("/photos")
	public String upload(@RequestParam String description,
			@RequestParam(required = false) List<String> tags,
			@RequestParam(defaultValue = "") String customTags,
			@RequestParam MultipartFile image,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		try {
			pictureService.create(session.getId(), description, tags, customTags, image);
			redirectAttributes.addFlashAttribute("notice", "Gambar berhasil diunggah.");
		} catch (IllegalArgumentException | IOException exception) {
			redirectAttributes.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/explore";
	}

	@PostMapping("/photos/{id}")
	public String update(@PathVariable String id,
			@RequestParam String description,
			@RequestParam(required = false) List<String> tags,
			@RequestParam(defaultValue = "") String customTags,
			@RequestParam(required = false) MultipartFile image,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		try {
			pictureService.update(id, session.getId(), description, tags, customTags, image);
			redirectAttributes.addFlashAttribute("notice", "Gambar berhasil diperbarui.");
		} catch (IllegalArgumentException | IOException exception) {
			redirectAttributes.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/explore";
	}

	@PostMapping("/photos/{id}/delete")
	public String delete(@PathVariable String id, HttpSession session, RedirectAttributes redirectAttributes) {
		try {
			pictureService.delete(id, session.getId());
			redirectAttributes.addFlashAttribute("notice", "Gambar berhasil dihapus.");
		} catch (IllegalArgumentException | IOException exception) {
			redirectAttributes.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/explore";
	}
}
