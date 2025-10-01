package com.example.favorites.service;

import com.example.favorites.dto.BookDTO;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExternalBookService {

    private final RestTemplate rest = new RestTemplate();

    @Cacheable("books")
    public BookDTO fetchBookByIsbn(String isbn, String baseUrl) {
        try {
            String url = baseUrl.endsWith("/") ? baseUrl + isbn : baseUrl + "/" + isbn;
            return rest.getForObject(url, BookDTO.class);
        } catch (Exception ex) {
            return null;
        }
    }
}
