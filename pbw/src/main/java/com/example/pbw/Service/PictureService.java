package com.example.pbw.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.pbw.model.Picture;

@Service
public class PictureService {
	private static final int DESCRIPTION_MAX_LENGTH = 120;
	private static final int TAG_MAX_LENGTH = 30;

	private final JdbcTemplate jdbcTemplate;
	private final Path uploadDirectory;

	public PictureService(JdbcTemplate jdbcTemplate, @Value("${app.upload-dir:uploads}") String uploadDirectory) {
		this.jdbcTemplate = jdbcTemplate;
		this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
	}

	@Transactional(readOnly = true)
	public List<Picture> findPictures(String description, String tags) {
		String descriptionQuery = description == null ? "" : description.trim().toLowerCase(Locale.ROOT);
		List<String> requiredTags = parseTags(tags);
		return jdbcTemplate.query(
				"SELECT id, owner_id, filename, description, uploaded_at FROM pictures ORDER BY uploaded_at DESC",
				(rs, rowNum) -> {
					String id = rs.getString("id");
					List<String> pictureTags = jdbcTemplate.query(
							"SELECT tag FROM picture_tags WHERE picture_id = ? ORDER BY tag",
							(tagRs, tagRowNum) -> tagRs.getString("tag"), id);
					return new Picture(id, rs.getString("owner_id"), rs.getString("filename"),
							rs.getString("description"), pictureTags,
							rs.getTimestamp("uploaded_at").toLocalDateTime());
				}).stream()
				.filter(picture -> picture.description().toLowerCase(Locale.ROOT).contains(descriptionQuery))
				.filter(picture -> picture.tags().containsAll(requiredTags))
				.toList();
	}

	@Transactional
	public Picture create(String ownerId, String description, List<String> tags, String customTags,MultipartFile image) throws IOException {
		String cleanDescription = validateDescription(description);
		List<String> cleanTags = combineTags(tags, customTags);
		String filename = storeImage(image);
		String id = UUID.randomUUID().toString();
		LocalDateTime uploadedAt = LocalDateTime.now();
		try {
			jdbcTemplate.update(
					"INSERT INTO pictures (id, owner_id, filename, description, uploaded_at) VALUES (?, ?, ?, ?, ?)",
					id, ownerId, filename, cleanDescription, uploadedAt);
			insertTags(id, cleanTags);
			return new Picture(id, ownerId, filename, cleanDescription, cleanTags, uploadedAt);
		} catch (RuntimeException exception) {
			Files.deleteIfExists(uploadDirectory.resolve(filename));
			throw exception;
		}
	}

	@Transactional
	public void update(String id, String ownerId, String description, List<String> tags, String customTags,
			MultipartFile replacementImage) throws IOException {
		Picture existing = findOwnedPicture(id, ownerId);
		String cleanDescription = validateDescription(description);
		List<String> cleanTags = combineTags(tags, customTags);
		String newFilename = replacementImage == null || replacementImage.isEmpty()
				? existing.filename()
				: storeImage(replacementImage);

		try {
			jdbcTemplate.update("UPDATE pictures SET filename = ?, description = ? WHERE id = ?",
					newFilename, cleanDescription, id);
			jdbcTemplate.update("DELETE FROM picture_tags WHERE picture_id = ?", id);
			insertTags(id, cleanTags);
		} catch (RuntimeException exception) {
			if (!newFilename.equals(existing.filename())) {
				Files.deleteIfExists(uploadDirectory.resolve(newFilename));
			}
			throw exception;
		}

		if (!newFilename.equals(existing.filename())) {
			Files.deleteIfExists(uploadDirectory.resolve(existing.filename()));
		}
	}

	@Transactional
	public void delete(String id, String ownerId) throws IOException {
		Picture existing = findOwnedPicture(id, ownerId);
		jdbcTemplate.update("DELETE FROM pictures WHERE id = ?", id);
		Files.deleteIfExists(uploadDirectory.resolve(existing.filename()));
	}

	private Picture findOwnedPicture(String id, String ownerId) {
		List<Picture> matches = jdbcTemplate.query(
				"SELECT id, owner_id, filename, description, uploaded_at FROM pictures WHERE id = ? AND owner_id = ?",
				(rs, rowNum) -> {
					List<String> pictureTags = jdbcTemplate.query(
							"SELECT tag FROM picture_tags WHERE picture_id = ? ORDER BY tag",
							(tagRs, tagRowNum) -> tagRs.getString("tag"), id);
					return new Picture(rs.getString("id"), rs.getString("owner_id"), rs.getString("filename"),
							rs.getString("description"), pictureTags,
							rs.getTimestamp("uploaded_at").toLocalDateTime());
				}, id, ownerId);
		if (matches.isEmpty()) {
			throw new IllegalArgumentException("Foto tidak ditemukan atau bukan milik sesi Anda.");
		}
		return matches.getFirst();
	}

	private String storeImage(MultipartFile image) throws IOException {
		if (image == null || image.isEmpty()) {
			throw new IllegalArgumentException("Pilih gambar yang ingin diunggah.");
		}
		if (image.getContentType() == null || !image.getContentType().startsWith("image/")) {
			throw new IllegalArgumentException("File yang diunggah harus berupa gambar.");
		}
		try (var input = image.getInputStream()) {
			if (ImageIO.read(input) == null) {
				throw new IllegalArgumentException("File gambar tidak valid atau formatnya tidak didukung.");
			}
		}

		Files.createDirectories(uploadDirectory);
		String extension = switch (image.getContentType().toLowerCase(Locale.ROOT)) {
			case "image/jpeg" -> ".jpg";
			case "image/png" -> ".png";
			case "image/gif" -> ".gif";
			case "image/bmp" -> ".bmp";
			default -> throw new IllegalArgumentException("Format gambar yang didukung: JPEG, PNG, GIF, atau BMP.");
		};
		String filename = UUID.randomUUID() + extension;
		try (var input = image.getInputStream()) {
			Files.copy(input, uploadDirectory.resolve(filename));
		}
		return filename;
	}

	private String validateDescription(String description) {
		if (description == null || description.isBlank()) {
			throw new IllegalArgumentException("Deskripsi gambar wajib diisi.");
		}
		String cleanDescription = description.trim();
		if (cleanDescription.length() > DESCRIPTION_MAX_LENGTH) {
			throw new IllegalArgumentException("Deskripsi maksimal 120 karakter.");
		}
		return cleanDescription;
	}

	private List<String> combineTags(List<String> selectedTags, String customTags) {
		Set<String> combined = new LinkedHashSet<>();
		if (selectedTags != null) {
			selectedTags.forEach(tag -> addTag(combined, tag));
		}
		if (customTags != null) {
			for (String tag : customTags.split(",")) {
				addTag(combined, tag);
			}
		}
		if (combined.isEmpty()) {
			throw new IllegalArgumentException("Pilih atau masukkan minimal satu tag.");
		}
		return List.copyOf(combined);
	}

	private void addTag(Set<String> tags, String tag) {
		String cleanTag = tag.trim().toLowerCase(Locale.ROOT);
		if (cleanTag.isEmpty()) {
			return;
		}
		if (cleanTag.length() > TAG_MAX_LENGTH) {
			throw new IllegalArgumentException("Setiap tag maksimal 30 karakter.");
		}
		tags.add(cleanTag);
	}

	private List<String> parseTags(String tags) {
		if (tags == null || tags.isBlank()) {
			return List.of();
		}
		List<String> parsed = new ArrayList<>();
		for (String tag : tags.split(",")) {
			if (!tag.isBlank()) {
				parsed.add(tag.trim().toLowerCase(Locale.ROOT));
			}
		}
		return parsed.stream().distinct().toList();
	}

	private void insertTags(String pictureId, List<String> tags) {
		for (String tag : tags) {
			jdbcTemplate.update("INSERT INTO picture_tags (picture_id, tag) VALUES (?, ?)", pictureId, tag);
		}
	}
}
