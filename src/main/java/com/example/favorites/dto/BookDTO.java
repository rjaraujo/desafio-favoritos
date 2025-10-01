package com.example.favorites.dto;

import java.util.List;

import lombok.Data;

@Data
public class BookDTO {
    private String title;
    private List<String> authors;
    private String publisher;
    private String isbn;

   
}
