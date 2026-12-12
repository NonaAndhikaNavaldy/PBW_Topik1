package com.example.pbw.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.pbw.model.Photo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPhotoRepository implements PhotoRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Photo> photoRowMapper = new RowMapper<Photo>() {
        @Override
        public Photo mapRow(ResultSet rs, int rowNum) throws SQLException {
            Photo photo = new Photo();
            photo.setId(rs.getLong("id"));
            photo.setTitle(rs.getString("title"));
            photo.setAuthorUsername(rs.getString("author_username"));
            photo.setImagePath(rs.getString("image_path"));
            return photo;
        }
    };

    private void syncPhotoTags(long photoId, List<String> tags) {
        // hapus relasi tag lama sebelum menyinkronkan tag terbaru
        jdbcTemplate.update("DELETE FROM photo_tags WHERE photo_id = ?", photoId);

        if (tags == null || tags.isEmpty()) {
            return;
        }

        for (int i = 0; i < tags.size(); i++) {
            String rawTag = tags.get(i);
            if (rawTag == null || rawTag.isBlank()) {
                continue;
            }

            // normalisasi nama tag agar konsisten dengan tabel tags
            String cleanTag = rawTag.trim().toLowerCase();

            List<Long> existingIds = jdbcTemplate.queryForList(
                    "SELECT id FROM tags WHERE LOWER(nama_tag) = LOWER(?)",
                    Long.class,
                    cleanTag
            );

            Long tagId;
            if (!existingIds.isEmpty()) {
                // gunakan id tag yang sudah ada
                tagId = existingIds.get(0);
            } else {
                // insert tag baru lalu ambil id hasil generate
                tagId = jdbcTemplate.queryForObject(
                        "INSERT INTO tags (nama_tag) VALUES (?) RETURNING id",
                        Long.class,
                        cleanTag
                );
            }

            if (tagId != null) {
                // hubungkan foto dengan tag di tabel join photo_tags
                jdbcTemplate.update(
                        "INSERT INTO photo_tags (photo_id, tag_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                        photoId,
                        tagId
                );
            }
        }
    }

    @Override
    public int countPhotos(List<String> tags, String keyword) {
        String sql = "SELECT COUNT(*) FROM photos p WHERE 1=1";
        List<Object> params = new ArrayList<Object>();

        if (tags != null) {
            for (int i = 0; i < tags.size(); i++) {
                String t = tags.get(i);
                if (t != null && !t.isBlank()) {
                    sql = sql + " AND EXISTS ("
                            + "SELECT 1 FROM photo_tags pt "
                            + "JOIN tags tg ON pt.tag_id = tg.id "
                            + "WHERE pt.photo_id = p.id AND LOWER(tg.nama_tag) = LOWER(?)"
                            + ")";
                    params.add(t.trim());
                }
            }
        }

        if (keyword != null && !keyword.isBlank()) {
            sql = sql + " AND LOWER(p.title) LIKE LOWER(?)";
            params.add("%" + keyword.trim() + "%");
        }

        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, params.toArray());
        if (total == null) {
            return 0;
        }
        return total;
    }

    @Override
    public List<Photo> findPhotosPage(List<String> tags, String keyword, String sort, int pageSize, int offset) {
        String sql = "SELECT p.id, p.title, p.author_username, p.image_path FROM photos p WHERE 1=1";
        List<Object> params = new ArrayList<Object>();

        if (tags != null) {
            for (int i = 0; i < tags.size(); i++) {
                String t = tags.get(i);
                if (t != null && !t.isBlank()) {
                    sql = sql + " AND EXISTS ("
                            + "SELECT 1 FROM photo_tags pt "
                            + "JOIN tags tg ON pt.tag_id = tg.id "
                            + "WHERE pt.photo_id = p.id AND LOWER(tg.nama_tag) = LOWER(?)"
                            + ")";
                    params.add(t.trim());
                }
            }
        }

        if (keyword != null && !keyword.isBlank()) {
            sql = sql + " AND LOWER(p.title) LIKE LOWER(?)";
            params.add("%" + keyword.trim() + "%");
        }

        if ("terlama".equalsIgnoreCase(sort)) {
            sql = sql + " ORDER BY p.id ASC";
        } else {
            sql = sql + " ORDER BY p.id DESC";
        }

        sql = sql + " LIMIT ? OFFSET ?";
        params.add(pageSize);
        params.add(offset);

        List<Photo> photos = jdbcTemplate.query(sql, photoRowMapper, params.toArray());
        String tagSql = "SELECT tg.nama_tag FROM photo_tags pt "
                + "JOIN tags tg ON pt.tag_id = tg.id "
                + "WHERE pt.photo_id = ? ORDER BY tg.nama_tag ASC";

        for (int i = 0; i < photos.size(); i++) {
            Photo p = photos.get(i);
            List<String> photoTags = jdbcTemplate.queryForList(tagSql, String.class, p.getId());
            p.setTags(photoTags);
        }

        return photos;
    }

    @Override
    public List<Photo> findById(long userId) {
        String sql = "SELECT p.id, p.title, p.author_username, p.image_path "
                + "FROM photos p "
                + "JOIN users u ON p.author_username = u.username "
                + "WHERE u.iduser = ? "
                + "ORDER BY p.id DESC";

        List<Photo> photos = jdbcTemplate.query(sql, photoRowMapper, userId);

        String tagSql = "SELECT tg.nama_tag FROM photo_tags pt "
                + "JOIN tags tg ON pt.tag_id = tg.id "
                + "WHERE pt.photo_id = ? ORDER BY tg.nama_tag ASC";

        for (int i = 0; i < photos.size(); i++) {
            Photo p = photos.get(i);
            List<String> photoTags = jdbcTemplate.queryForList(tagSql, String.class, p.getId());
            p.setTags(photoTags);
        }

        return photos;
    }

    @Override
    public Optional<Photo> findPhotoById(long id) {
        String sql = "SELECT id, title, author_username, image_path FROM photos WHERE id = ?";
        List<Photo> list = jdbcTemplate.query(sql, photoRowMapper, id);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Photo photo = list.get(0);
        String tagSql = "SELECT tg.nama_tag FROM photo_tags pt "
                + "JOIN tags tg ON pt.tag_id = tg.id "
                + "WHERE pt.photo_id = ? ORDER BY tg.nama_tag ASC";
        photo.setTags(jdbcTemplate.queryForList(tagSql, String.class, id));
        return Optional.of(photo);
    }

    @Override
    public List<String> findAllTagNames() {
        return jdbcTemplate.queryForList("SELECT nama_tag FROM tags ORDER BY nama_tag ASC", String.class);
    }

    @Override
    public Photo savePhoto(String title, String authorUsername, String imagePath, List<String> tags) {
        // insert baris foto baru dan ambil id hasil SERIAL PostgreSQL
        Long newId = jdbcTemplate.queryForObject(
                "INSERT INTO photos (title, author_username, image_path) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                title,
                authorUsername,
                imagePath
        );

        long id = 0L;
        if (newId != null) {
            id = newId;
        }

        // simpan relasi tag ke photo_tags
        syncPhotoTags(id, tags);

        Photo created = new Photo();
        created.setId(id);
        created.setTitle(title);
        created.setAuthorUsername(authorUsername);
        created.setImagePath(imagePath);
        if (tags != null) {
            created.setTags(tags);
        } else {
            created.setTags(new ArrayList<String>());
        }
        return created;
    }

    @Override
    public boolean updatePhoto(long photoId, String authorUsername, String title, String imagePath, List<String> tags) {
        int updated;
        if (imagePath != null && !imagePath.isBlank()) {
            // update judul sekaligus path gambar jika ada path baru
            updated = jdbcTemplate.update(
                    "UPDATE photos SET title = ?, image_path = ? WHERE id = ? AND author_username = ?",
                    title,
                    imagePath,
                    photoId,
                    authorUsername
            );
        } else {
            // pertahankan image_path lama jika imagePath kosong
            updated = jdbcTemplate.update(
                    "UPDATE photos SET title = ? WHERE id = ? AND author_username = ?",
                    title,
                    photoId,
                    authorUsername
            );
        }

        if (updated == 0) {
            return false;
        }

        // sinkronkan ulang tag setelah update foto berhasil
        syncPhotoTags(photoId, tags);
        return true;
    }

    @Override
    public boolean deletePhoto(long photoId, String authorUsername) {
        // hapus foto hanya jika milik authorUsername; photo_tags terhapus otomatis via ON DELETE CASCADE
        int deleted = jdbcTemplate.update(
                "DELETE FROM photos WHERE id = ? AND author_username = ?",
                photoId,
                authorUsername
        );
        return deleted > 0;
    }
}