package com.example.pbw.repository;

import java.util.List;
import java.util.Optional;
import com.example.pbw.model.Photo;



public interface PhotoRepository {
    int countPhotos(List<String> tags, String keyword);

    List<Photo> findPhotosPage(List<String> tags, String keyword, String sort, int pageSize, int offset);
    List<Photo> findById(long userId);
    Optional<Photo> findPhotoById(long id);
    List<String> findAllTagNames();

    Photo savePhoto(String title, String authorUsername, String imagePath, List<String> tags);
    boolean updatePhoto(long photoId, String authorUsername, String title, String imagePath, List<String> tags);
    boolean deletePhoto(long photoId, String authorUsername);
}