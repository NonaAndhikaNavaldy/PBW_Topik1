package com.example.pbw.Model;
import java.util.ArrayList;
import java.util.List;

public class Photo {
    private Long id;
    private String title;
    private String authorUsername;
    private List<String> tags;
    private String imagePath;

    public Photo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        if(tags == null){
            this.tags = new ArrayList<String>();
        }else{
            this.tags = tags;
        }
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}