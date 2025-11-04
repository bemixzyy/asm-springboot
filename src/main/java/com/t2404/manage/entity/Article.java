package com.t2404.manage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "articles")
public class Article {

    @Id

    private String url;

    private String title;

    private String description;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String imageUrl;
}
