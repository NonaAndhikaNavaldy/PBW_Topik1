package com.example.pbw.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.pbw.dto.TagAdminDto;
import com.example.pbw.dto.TagStatistikDto;
import com.example.pbw.dto.UserAdminDto;

@Repository
public class JdbcAdminRepository implements AdminRepository {
    
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcAdminRepository(JdbcTemplate  jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override  
    public List<UserAdminDto> findUsers(String keyword, String sort,int limit, int offset){

        String orderBy = "username ASC";

        if("username_descending".equals(sort)){
            orderBy = "username DESC";
        } else if ("nama_ascending".equals(sort)){
            orderBy = "name ASC";
        } else if ("nama_descending".equals(sort)){
            orderBy = "name DESC";
        }

        String sql = "SELECT iduser, username, name FROM users " +
                     "WHERE role = 'PENGGUNA' AND (username ILIKE ? OR name ILIKE ?) " +
                     "ORDER BY " + orderBy + " LIMIT ? OFFSET ?";

        String pola = buatPolaPencarian(keyword);
        return jdbcTemplate.query(sql, this::mapRowToUser, pola, pola, limit, offset);
    }

    @Override
    public int countUsers(String keyword){
        String sql = "SELECT COUNT(*) FROM users " +
                     "WHERE role = 'PENGGUNA' AND (username ILIKE ? OR name ILIKE ?)";
        String pola = buatPolaPencarian(keyword);
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, pola, pola);
        
        if(total != null){
            return total;
        } else {
            return 0;
        }
    }

    @Override
    public void deleteUser(long userId) {
        jdbcTemplate.update("DELETE FROM users WHERE iduser = ? AND role = 'PENGGUNA'", userId);
    }

    private UserAdminDto mapRowToUser(ResultSet rs, int rowNum) throws SQLException {
        return new UserAdminDto(
                rs.getLong("iduser"),
                rs.getString("username"),
                rs.getString("name")
        );
    }





    @Override
    public List<TagAdminDto> findTags(String keyword, String sort, int limit, int offset) {
        
        String orderBy = "t.nama_tag ASC";

        if ("nama_descending".equals(sort)) {
            orderBy = "t.nama_tag DESC";
        }

        String sql = "SELECT t.id, t.nama_tag, COUNT(pt.photo_id) AS jumlah_gambar " +
                     "FROM tags t " +
                     "LEFT JOIN photo_tags pt ON t.id = pt.tag_id " +
                     "WHERE t.nama_tag ILIKE ? " +
                     "GROUP BY t.id, t.nama_tag " +
                     "ORDER BY " + orderBy + " LIMIT ? OFFSET ?";

        String pola = buatPolaPencarian(keyword);
        return jdbcTemplate.query(sql, this::mapRowToTag, pola, limit, offset);
    }

    @Override
    public int countTags(String keyword) {
        String sql = "SELECT COUNT(*) FROM tags WHERE nama_tag ILIKE ?";
        String pola = buatPolaPencarian(keyword);
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, pola);
        
        if(total != null){
            return total;
        } else {
            return 0;
        }
    }

    @Override
    public boolean isTagExists(String namaTag) {
        String sql = "SELECT COUNT(*) FROM tags WHERE LOWER(nama_tag) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, namaTag);
        return count != null && count > 0;
    }

    @Override
    public void insertTag(String namaTag) {
        jdbcTemplate.update("INSERT INTO tags (nama_tag) VALUES (?)", namaTag);
    }

    @Override
    public void deleteTag(int tagId) {
        jdbcTemplate.update("DELETE FROM tags WHERE id = ?", tagId);
    }

    private TagAdminDto mapRowToTag(ResultSet rs, int rowNum) throws SQLException {
        return new TagAdminDto(
                rs.getInt("id"),
                rs.getString("nama_tag"),
                rs.getInt("jumlah_gambar")
        );
    }




    
    @Override
    public int countAllImages() {
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM photos", Integer.class);
       
        if(total != null){
            return total;
        } else {
            return 0;
        }
    }

    @Override
    public List<TagStatistikDto> getTagStatistik() {
        String sql = "SELECT t.id, t.nama_tag, COUNT(pt.photo_id) AS jumlah_gambar " +
                     "FROM tags t " +
                     "LEFT JOIN photo_tags pt ON t.id = pt.tag_id " +
                     "GROUP BY t.id, t.nama_tag " +
                     "ORDER BY jumlah_gambar DESC, t.nama_tag ASC";

        List<TagAdminDto> rawList = jdbcTemplate.query(sql, this::mapRowToTag);

        int maxJumlah;
        if (rawList.isEmpty()) {
            maxJumlah = 0;
        } else {
            maxJumlah = rawList.get(0).getJumlahGambar();
        }

        List<TagStatistikDto> hasil = new ArrayList<>();
    
        for (int i = 0; i < rawList.size(); i++) {
            TagAdminDto item = rawList.get(i);
            int jml = item.getJumlahGambar();
            
            int lebarBar = 0;
            if (maxJumlah > 0) {
                lebarBar = (int) Math.round((jml * 100.0) / maxJumlah);
            } 
            
            hasil.add(new TagStatistikDto(item.getNamaTag(), jml, lebarBar));
        }
        return hasil;
    }
    
    private String buatPolaPencarian(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return "%%";
        } else {
            return "%" + keyword.trim() + "%";
        }
    }
}
 