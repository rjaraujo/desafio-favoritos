package com.example.favorites.controller;

import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; // Importado para o teste POST
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.favorites.entity.FavoriteItem;
// Importe as dependências que seu FavoriteService usa, para que o Spring possa
// criar o mock do Service sem falhar.
import com.example.favorites.service.ExternalBookService;
import com.example.favorites.service.FavoriteKafkaProducer;
import com.example.favorites.service.FavoriteService;
import com.fasterxml.jackson.databind.ObjectMapper;

// FIX CRÍTICO: Exclui a auto-configuração de segurança que está buscando pelo JwtService
@WebMvcTest(
    controllers = FavoriteController.class,
    excludeAutoConfiguration = {
        SecurityAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class
    }
)
class FavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Mock do serviço principal
    @MockBean
    private FavoriteService favoriteService;

    // Mocks das dependências do FavoriteService (para evitar falha no contexto)
    @MockBean
    private FavoriteKafkaProducer kafkaProducer;
    @MockBean
    private ExternalBookService externalBookService;

    private final Long clientId = 1L;
    private final String isbn = "9788575223308";
    private final String baseUrl = "/api/clients/" + clientId + "/favorites";

    // --- TESTES GET ---

   /* @Test
    void getFavorites_List_Success() throws Exception {
        // Given
        FavoriteItem item = new FavoriteItem();
        item.setIsbn(isbn);
        item.setTitle("Livro de Teste");
        List<FavoriteItem> mockList = List.of(item);

        when(favoriteService.getFavoritesByClientId(clientId)).thenReturn(mockList);

        // When / Then
        mockMvc.perform(get(baseUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].isbn", is(isbn)));
    }

    // --- TESTES POST (Batch Assíncrono com Kafka) ---

    @Test
    void addMultipleFavoritesAsync_Success() throws Exception {
        // Given
        List<String> isbns = List.of("978-0134494166", "978-1617291999");

        // When / Then
        // FIX LÓGICO: Usar POST e assumir o endpoint de batch (e.g., "/batch")
        mockMvc.perform(post(baseUrl + "/batch") 
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(isbns)))
                // Espera 202 Accepted para processamento assíncrono
                .andExpect(status().isAccepted())
                .andExpect(content().string(is(
                    String.format("Solicitação de adição de %d favoritos enviada para processamento.", isbns.size()))));
    }
    */
}