package com.example.pbw.Repository;

import com.example.pbw.Model.Photo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
            photo.setTag(rs.getString("tag"));
            photo.setImagePath(rs.getString("image_path"));
            return photo;
        }
    };

    @Override
    public int countPhotos(String tag, String keyword) {
        String sql = "SELECT COUNT(*) FROM photos WHERE 1=1";
        List<Object> params = new ArrayList<Object>();

        if (tag != null && !tag.isBlank()) {
            sql = sql + " AND LOWER(tag) = LOWER(?)";
            params.add(tag.trim());
        }

        if (keyword != null && !keyword.isBlank()) {
            sql = sql + " AND LOWER(title) LIKE LOWER(?)";
            params.add("%" + keyword.trim() + "%");
        }

        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, params.toArray());
        if (total == null) {
            return 0;
        }
        return total;
    }

    @Override
    public List<Photo> findPhotosPage(String tag, String keyword, String sort, int pageSize, int offset) {
        String sql = "SELECT id, title, author_username, tag, image_path FROM photos WHERE 1=1";
        List<Object> params = new ArrayList<Object>();

        if (tag != null && !tag.isBlank()) {
            sql = sql + " AND LOWER(tag) = LOWER(?)";
            params.add(tag.trim());
        }

        if (keyword != null && !keyword.isBlank()) {
            sql = sql + " AND LOWER(title) LIKE LOWER(?)";
            params.add("%" + keyword.trim() + "%");
        }

        if ("terlama".equalsIgnoreCase(sort)) {
            sql = sql + " ORDER BY id ASC";
        } else {
            sql = sql + " ORDER BY id DESC";
        }

        sql = sql + " LIMIT ? OFFSET ?";
        params.add(pageSize);
        params.add(offset);

        return jdbcTemplate.query(sql, photoRowMapper, params.toArray());
    }
}