package com.example.favorites.dto;

import java.util.List;

import lombok.Data;

/**
 * DTO para receber a lista de ISBNs na requisição POST /batch.
 */
@Data
public class FavoriteBatchRequest {
    private List<String> isbns;
    private Long clientId; // Opcional, mas útil se o clientId não vier na URL

}