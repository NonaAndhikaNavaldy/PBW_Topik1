package com.example.pbw.Repository;

import com.example.pbw.Model.Photo;
import java.util.List;

public interface PhotoRepository {
    int countPhotos(String tag, String keyword);

    List<Photo> findPhotosPage(String tag, String keyword, String sort, int pageSize, int offset);
}