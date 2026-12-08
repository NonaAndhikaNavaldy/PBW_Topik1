package com.example.pbw.model;

import java.time.LocalDateTime;
import java.util.List;

public record Picture(
		String id,
		String ownerId,
		String filename,
		String description,
		List<String> tags,
		LocalDateTime uploadedAt) {
}
