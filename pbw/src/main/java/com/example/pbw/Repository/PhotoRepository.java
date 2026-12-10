package com.example.pbw.repository;

import java.util.List;

import com.example.pbw.model.Photo;

public interface PhotoRepository {
    int countPhotos(List<String> tags, String keyword);

    List<Photo> findPhotosPage(List<String> tags, String keyword, String sort, int pageSize, int offset);
    List<Photo> findById(long userId);
}