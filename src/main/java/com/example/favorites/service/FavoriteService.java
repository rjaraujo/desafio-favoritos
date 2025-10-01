package com.example.favorites.service;

import com.example.favorites.entity.Client;
import com.example.favorites.entity.FavoriteItem;
import com.example.favorites.repository.ClientRepository;
import com.example.favorites.repository.FavoriteItemRepository;
import com.example.favorites.dto.BookDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.env.Environment;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class FavoriteService {

    private final FavoriteItemRepository favoriteRepo;
    private final ClientRepository clientRepo;
    private final ExternalBookService bookService;
    private final FavoriteKafkaProducer kafkaProducer; 
    private final String baseIsbnUrl;

    public FavoriteService(FavoriteItemRepository favoriteRepo, ClientRepository clientRepo, 
                           ExternalBookService bookService, FavoriteKafkaProducer kafkaProducer, Environment env) {
        this.favoriteRepo = favoriteRepo;
        this.clientRepo = clientRepo;
        this.bookService = bookService;
        this.kafkaProducer = kafkaProducer;
        this.baseIsbnUrl = env.getProperty("app.externalIsbnUrl", "https://brasilapi.com.br/api/isbn/v1/");
    }

    // --- Métodos de Consulta ---
    
    /**
     * MÉTODO NOVO: Retorna todos os itens favoritos de um cliente específico.
     * @param clientId O ID do cliente.
     * @return Lista de FavoriteItem.
     */
    public List<FavoriteItem> getFavoritesByClientId(Long clientId) {
        // Usa o novo método do repositório para buscar todos os favoritos do cliente.
        // Se o cliente não tiver favoritos, retorna uma lista vazia.
        return favoriteRepo.findByClientId(clientId);
    }

    // --- Métodos Síncronos ---

    @Transactional
    public FavoriteItem addBookToFavorites(Long clientId, String isbn) {
        Client client = clientRepo.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
        if (favoriteRepo.existsByClientIdAndIsbn(clientId, isbn)) {
            throw new IllegalStateException("Livro já está nos favoritos");
        }
        
        BookDTO book = bookService.fetchBookByIsbn(isbn, baseIsbnUrl);
        
        if (book == null) throw new IllegalArgumentException("Livro não encontrado na API externa");

        FavoriteItem item = new FavoriteItem();
        item.setIsbn(isbn);
        item.setTitle(book.getTitle());
        item.setAuthors(book.getAuthors() == null ? null : String.join(", ", book.getAuthors()));
        item.setPublisher(book.getPublisher());
        item.setClient(client);

        client.getFavorites().add(item);
        clientRepo.save(client);
        return item;
    }

    @Transactional
    public void removeBookFromFavorites(Long clientId, String isbn) {
        favoriteRepo.deleteByClientIdAndIsbn(clientId, isbn);
    }
    
    // --- Métodos Assíncronos (Kafka) ---

    public CompletableFuture<Void> requestBatchAddition(Long clientId, List<String> isbns) {
        clientRepo.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));

        for (String isbn : isbns) {
            kafkaProducer.sendFavoriteAddition(clientId, isbn);
        }
        
        return CompletableFuture.completedFuture(null);
    }

    public void processSingleFavoriteAddition(Long clientId, String isbn) {
        Client client = clientRepo.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
        
        if (favoriteRepo.existsByClientIdAndIsbn(clientId, isbn)) {
            return;
        }

        BookDTO book = bookService.fetchBookByIsbn(isbn, baseIsbnUrl);

        if (book == null) {
            throw new IllegalArgumentException(String.format("Livro com ISBN %s não encontrado na API externa. Falha permanente.", isbn));
        }

        FavoriteItem item = new FavoriteItem();
        item.setIsbn(isbn);
        item.setTitle(book.getTitle());
        item.setAuthors(book.getAuthors() == null ? null : String.join(", ", book.getAuthors()));
        item.setPublisher(book.getPublisher());
        item.setClient(client);

        client.getFavorites().add(item);
        favoriteRepo.save(item); // Salva o item favorito
    }
}