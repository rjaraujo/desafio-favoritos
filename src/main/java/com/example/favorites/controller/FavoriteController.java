package com.example.favorites.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.favorites.entity.FavoriteItem;
import com.example.favorites.service.FavoriteService;

@RestController
@RequestMapping("/api/clients/{clientId}/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // --- Endpoint GET (para completar) ---
    // Você precisa adicionar o método GET/Listar favoritos aqui

    // --- Endpoint POST (Item Único) ---
    @PostMapping
    public ResponseEntity<?> addFavorite(@PathVariable Long clientId, @RequestParam String isbn) {
        try {
            FavoriteItem item = favoriteService.addBookToFavorites(clientId, isbn);
            return ResponseEntity.ok(item);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("Erro interno");
        }
    }
    
    // --- Endpoint POST (Batch Assíncrono com Kafka) ---
    
    @PostMapping("/batch")
    public ResponseEntity<?> addMultipleFavoritesAsync(@PathVariable Long clientId, 
                                                            @RequestBody List<String> isbns) {
        
        if (isbns == null || isbns.isEmpty()) {
            return ResponseEntity.badRequest().body("A lista de ISBNs não pode ser vazia.");
        }
        
        try {
            // Chama o método do Service que inicia o processamento assíncrono via Kafka
            favoriteService.requestBatchAddition(clientId, isbns);
            
            // Retorna 202 (Accepted) para indicar que a requisição foi aceita e será processada.
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                                 .body(String.format("Solicitação de adição de %d favoritos enviada para processamento.", isbns.size()));
        } catch (IllegalArgumentException ex) {
             return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("Erro interno ao enviar a requisição de lote.");
        }
    }
    
    // ... (Outros métodos como GET e DELETE)
}