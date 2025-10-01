package com.example.favorites.listener;

import java.util.List;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.favorites.service.FavoriteService;

@Component
public class FavoriteKafkaConsumer {

    private final FavoriteService favoriteService;
    private static final String FAVORITES_BATCH_TOPIC = "favorites-batch-request";

    public FavoriteKafkaConsumer(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /**
     * Escuta o tópico de requisições em lote.
     * @param isbns A lista de ISBNs contida no payload da mensagem.
     * @param clientIdString A chave da mensagem (o ID do cliente).
     */
    @KafkaListener(topics = FAVORITES_BATCH_TOPIC, groupId = "favorite-batch-group")
    public void listen(List<String> isbns, @org.springframework.messaging.handler.annotation.Header(org.springframework.kafka.support.KafkaHeaders.RECEIVED_KEY) String clientIdString) {
        Long clientId = Long.valueOf(clientIdString);
        
        System.out.println("Recebendo batch para Cliente ID: " + clientId + " com " + isbns.size() + " itens.");
        
        // Itera sobre o lote e processa cada item individualmente.
        for (String isbn : isbns) {
            try {
                // Chama o método do Service que possui o @Retryable e o @Transactional
                favoriteService.processSingleFavoriteAddition(clientId, isbn);
            } catch (Exception e) {
                // Se a retentativa falhar, a exceção é lançada.
                // O mecanismo do Kafka irá lidar com esta falha (DLT, reprocessamento, etc. dependendo da configuração).
                System.err.println("Falha final ao processar ISBN " + isbn + " para Cliente ID " + clientId + ". Causa: " + e.getMessage());
            }
        }
    }
}