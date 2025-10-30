package com.t2404.manage.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

@Entity
@Table(name = "dishes")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Many-to-One ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @JsonBackReference
    @NotNull(message = "Category must not be null")
    private Category category;

    @NotBlank(message = "Dish name is required")
    @Size(max = 150, message = "Dish name must not exceed 150 characters")
    @Column(name = "name", nullable = false, length = 150, columnDefinition = "VARCHAR(150)")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Column(name = "price", nullable = false, columnDefinition = "DECIMAL")
    private Double price;

    @PastOrPresent(message = "Start date cannot be in the future")
    @Column(name = "start_date", columnDefinition = "DATETIME")
    private Date startDate;

    @PastOrPresent(message = "Last modified date cannot be in the future")
    @Column(name = "last_modified_date", columnDefinition = "DATETIME")
    private Date lastModifiedDate;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false, columnDefinition = "VARCHAR(20)")
    private DishStatus status;
}
