package com.projectfood.entity;



import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Restaurant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Column(unique=true) private String name;
    @NotBlank private String description;
    @Column(name = "image_url", length = 1000)
    private String imageUrl;
    @NotBlank private String location;
    @NotBlank private String city;
    @DecimalMin("0.0") @DecimalMax("5.0") private Double rating;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}
