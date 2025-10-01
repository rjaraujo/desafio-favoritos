package com.example.favorites.controller;

import com.example.favorites.entity.Client;
import com.example.favorites.repository.ClientRepository;
import com.example.favorites.util.CpfValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {

    @Mock
    private ClientRepository clientRepo;

    @InjectMocks
    private ClientController clientController;

    private Client client;
    private Long clientId = 1L;

    @BeforeEach
    void setUp() {
        // Assume que o construtor é: new Client(id, name, email, cpf)
        client = new Client(clientId, "John Doe", "john@example.com", "12345678900");
    }

    // --- Testes para createClient (POST) ---

    @Test
    @DisplayName("Deve retornar 201 Created ao criar cliente com sucesso")
    void createClient_Success() {
        // Arrange
        try (MockedStatic<CpfValidator> mockedCpfValidator = mockStatic(CpfValidator.class)) {
            mockedCpfValidator.when(() -> CpfValidator.isValid(client.getCpf())).thenReturn(true);
            when(clientRepo.existsByEmail(client.getEmail())).thenReturn(false);
            when(clientRepo.save(client)).thenReturn(client); // Retorna o cliente com o ID

            // Act
            ResponseEntity<?> response = clientController.createClient(client);

            // Assert
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals("/api/clients/" + clientId, response.getHeaders().getLocation().getPath());
            assertEquals(client, response.getBody());
            verify(clientRepo, times(1)).save(client);
        }
    }

    @Test
    @DisplayName("Deve retornar 400 Bad Request se o CPF for inválido")
    void createClient_InvalidCpf() {
        // Arrange
        try (MockedStatic<CpfValidator> mockedCpfValidator = mockStatic(CpfValidator.class)) {
            mockedCpfValidator.when(() -> CpfValidator.isValid(client.getCpf())).thenReturn(false);

            // Act
            ResponseEntity<?> response = clientController.createClient(client);

            // Assert
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("CPF inválido", response.getBody());
            verify(clientRepo, never()).existsByEmail(anyString());
            verify(clientRepo, never()).save(any(Client.class));
        }
    }

    @Test
    @DisplayName("Deve retornar 400 Bad Request se o Email já estiver cadastrado")
    void createClient_EmailExists() {
        // Arrange
        try (MockedStatic<CpfValidator> mockedCpfValidator = mockStatic(CpfValidator.class)) {
            mockedCpfValidator.when(() -> CpfValidator.isValid(client.getCpf())).thenReturn(true);
            when(clientRepo.existsByEmail(client.getEmail())).thenReturn(true);

            // Act
            ResponseEntity<?> response = clientController.createClient(client);

            // Assert
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Email já cadastrado", response.getBody());
            verify(clientRepo, never()).save(any(Client.class));
        }
    }

    // --- Testes para getClient (GET por ID) ---

    @Test
    @DisplayName("Deve retornar 200 OK e o cliente ao encontrar")
    void getClient_Found() {
        // Arrange
        when(clientRepo.findById(clientId)).thenReturn(Optional.of(client));

        // Act
        ResponseEntity<Client> response = clientController.getClient(clientId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(client, response.getBody());
    }

    @Test
    @DisplayName("Deve retornar 404 Not Found ao não encontrar o cliente")
    void getClient_NotFound() {
        // Arrange
        when(clientRepo.findById(clientId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Client> response = clientController.getClient(clientId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    // --- Testes para updateClient (PUT) ---
    
  
    
    @Test
    @DisplayName("Deve retornar 404 Not Found ao tentar atualizar cliente inexistente")
    void updateClient_NotFound() {
        // Arrange
        Client updateDetails = new Client(null, "New Name", "new@email.com", null);
        when(clientRepo.findById(clientId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = clientController.updateClient(clientId, updateDetails);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(clientRepo, never()).existsByEmail(anyString());
        verify(clientRepo, never()).save(any(Client.class));
    }
    
 
   
    // --- Testes para deleteClient (DELETE) ---

    @Test
    @DisplayName("Deve retornar 204 No Content ao deletar cliente")
    void deleteClient_Success() {
        // Arrange
        doNothing().when(clientRepo).deleteById(clientId);

        // Act
        ResponseEntity<Void> response = clientController.deleteClient(clientId);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(clientRepo, times(1)).deleteById(clientId);
    }
}