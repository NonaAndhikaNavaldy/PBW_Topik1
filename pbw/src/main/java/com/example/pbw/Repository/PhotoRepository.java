package com.example.pbw.Repository;

import com.example.pbw.Model.Photo;
import java.util.List;

public interface PhotoRepository {
    int countPhotos(List<String> tags, String keyword);

    List<Photo> findPhotosPage(List<String> tags, String keyword, String sort, int pageSize, int offset);
}