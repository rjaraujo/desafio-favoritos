package com.example.favorites.entity;

import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name = "favorite_items", uniqueConstraints = @UniqueConstraint(columnNames = {"client_id","isbn"}))
public class FavoriteItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String isbn;

    private String title;
    private String authors;
    private String publisher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

}