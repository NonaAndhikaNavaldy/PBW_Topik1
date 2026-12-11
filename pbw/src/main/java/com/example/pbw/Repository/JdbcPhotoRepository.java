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
}