package com.quickserve.dto;

public class CategoryDto {
    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
    private String imageUrl;

    public CategoryDto() {}

    public CategoryDto(Long id, String name, String description, Boolean isActive, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
