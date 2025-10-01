package com.example.favorites.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    // Injeta o nome do tópico single
    @Value("${kafka.topic.favorites.add}")
    private String singleTopicName;

    // Injeta o nome do tópico batch
    @Value("${kafka.topic.favorites.batch}")
    private String batchTopicName;

    /**
     * Cria o tópico para requisições de itens únicos.
     */
    @Bean
    public NewTopic favoriteSingleTopic() {
        return TopicBuilder.name(singleTopicName)
                           .partitions(3)  
                           .replicas(1)    
                           .build();
    }

    /**
     * Cria o tópico para requisições de processamento em lote.
     */
    @Bean
    public NewTopic favoriteBatchTopic() {
        return TopicBuilder.name(batchTopicName)
                           .partitions(5)  // Mais partições para maior paralelismo de lote
                           .replicas(1)    
                           .build();
    }
}