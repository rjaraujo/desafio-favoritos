# Desafio - Lista de Livros Favoritos (Spring Boot, Java 21)

Projeto de exemplo para o desafio técnico — API REST para gerenciar clientes e suas listas de livros favoritos.

Visão Geral 

Este projeto implementa uma API RESTful para gerenciar clientes e suas listas de livros favoritos.
O principal destaque é a funcionalidade de inclusão de múltiplos livros em lote, que é processada de forma assíncrona 
utilizando Apache Kafka e Spring Retry, garantindo escalabilidade e tolerância a falhas contra indisponibilidade da API 
externa de dados de livros. 

Tecnologias Utilizadas:

Java 21 

Spring Boot 3 

Spring Data JPA / Hibernate 

Apache Kafka / Spring Kafka 

Spring Retry / Spring AOP 

Spring Cache 

Docker

Brasil API 


Exemplo de Requisição Assíncrona (POST /api/clients/1/favorites/batch) 

JSON 

{ 
   "isbns": [ 
       "9788575223308", 
       "9788573089606", 
       "1234567890123" 
   ] 
} 
 
 
Arquitetura de Robustez e Otimização 

O projeto foi projetado com foco em performance e integridade: 

Idempotência e Unicidade: 

O banco de dados possui uma restrição única na combinação (client_id, isbn). 

A lógica de inclusão (FavoriteService.processSingleFavoriteAddition) verifica a duplicidade antes de chamar a API externa, otimizando o processo para itens já existentes e garantindo que o reprocessamento de mensagens do Kafka não duplique dados. 

Tolerância a Falhas (Spring Retry): 

O método processSingleFavoriteAddition é anotado com @Retryable. Se a API externa (brasilapi.com.br) estiver temporariamente inacessível, o serviço tentará novamente a consulta (até 3 vezes) antes de falhar e, potencialmente, depender da configuração do Kafka para lidar com a falha final (ex: Dead Letter Topic). 

Processamento Assíncrono (Kafka): 

O endpoint de batch (/batch) desacopla a requisição HTTP do processamento pesado. O cliente recebe uma resposta 202 Accepted enquanto os detalhes dos livros são buscados e salvos em segundo plano. 

Cache de ISBN: 

O ExternalBookService usa @Cacheable("books"). Se múltiplos clientes (ou múltiplas requisições em lote) solicitarem o mesmo ISBN, o detalhe do livro é buscado na API externa apenas na primeira vez, acelerando drasticamente as consultas subsequentes. 



## Como rodar

1. Build:
   ```bash
   mvn clean package 
   
2. Subir com Docker Compose:
   ```bash
   docker compose up --build
   ```	
3. API em: http://localhost:8080

## Endpoints principais

- POST /api/clients
- GET /api/clients/{id}
- PUT /api/clients/{id}
- DELETE /api/clients/{id}
- POST /api/clients/{clientId}/favorites?isbn={isbn}
- DELETE /api/clients/{clientId}/favorites?isbn={isbn}

## Observações

- A API externa de livros usada é: https://brasilapi.com.br/api/isbn/v1/{isbn}
- Validação de CPF é simplificada (implemente completo para produção).
