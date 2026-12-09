package com.example.pbw.Repository;

import com.example.pbw.dto.TagAdminDto;
import com.example.pbw.dto.TagStatistikDto;
import com.example.pbw.dto.UserAdminDto;
import java.util.List;


public interface AdminRepository {
    
    //Pengguna (admin)
    List<UserAdminDto> findUsers(String keyword, String sort ,int limit, int offset);
    int countUsers(String keyword);
    void deleteUser(long userId);

    //Tag (admin)
    List<TagAdminDto> findTags(String keyword, String sort, int limit, int offset);
    int countTags(String keyword);
    boolean isTagExists(String namaTag);
    void insertTag(String namaTag);
    void deleteTag(int tagId);

    //Statistik (admin)
    int countAllImages();
    List<TagStatistikDto> getTagStatistik(int totalGambar);
}