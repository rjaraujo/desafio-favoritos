package com.example.favorites.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper; // Necessário para serializar listas
    
    // Tópico para processamento de item único (anteriormente definido)
    @Value("${kafka.topic.favorites.add}")
    private String favoritesTopic; 
    
    // Novo tópico para processamento em lote (adicione ao application.properties)
    @Value("${kafka.topic.favorites.batch}") 
    private String favoritesBatchTopic; 

    public FavoriteKafkaProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Envia uma mensagem para o Kafka com um item favorito individual.
     */
    public void sendFavoriteAddition(Long clientId, String isbn) {
        String message = clientId + ":" + isbn;
        String key = clientId.toString(); 
        kafkaTemplate.send(favoritesTopic, key, message);
    }
    
    /**
     * MÉTODO REQUERIDO PELO TESTE. Envia a lista completa de ISBNs em uma única mensagem Kafka.
     */
    public void sendBatchRequest(Long clientId, List<String> isbns) {
        try {
            // Serializa a lista completa de ISBNs em uma string JSON
            String isbnsJson = objectMapper.writeValueAsString(isbns);
            
            // Cria a mensagem no formato "clientId:ListaJSON"
            String message = clientId + ":" + isbnsJson;
            
            // Usa o ClientId como chave
            String key = clientId.toString();

            // Envia para o tópico de lote
            kafkaTemplate.send(favoritesBatchTopic, key, message);
            
            System.out.println("Mensagem Kafka BATCH enviada: " + message + " para o tópico " + favoritesBatchTopic);

        } catch (JsonProcessingException e) {
            // Em caso de falha na serialização
            throw new RuntimeException("Erro ao serializar a lista de ISBNs para o Kafka", e);
        }
    }
}