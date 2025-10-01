package com.example.favorites.controller;

import com.example.favorites.entity.Client;
import com.example.favorites.repository.ClientRepository;
import com.example.favorites.util.CpfValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientRepository clientRepo;

    public ClientController(ClientRepository clientRepo) {
        this.clientRepo = clientRepo;
    }

    @PostMapping
    public ResponseEntity<?> createClient(@Validated @RequestBody Client client) {
        if (!CpfValidator.isValid(client.getCpf())) {
            return ResponseEntity.badRequest().body("CPF inválido");
        }
        if (clientRepo.existsByEmail(client.getEmail())) {
            return ResponseEntity.badRequest().body("Email já cadastrado");
        }
        Client saved = clientRepo.save(client);
        return ResponseEntity.created(URI.create("/api/clients/" + saved.getId())).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClient(@PathVariable Long id) {
        return clientRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }




 // ClientController.java - Método updateClient CORRIGIDO

     @PutMapping("/{id}")
     public ResponseEntity<?> updateClient(@PathVariable Long id, @RequestBody Client updated) {
         return clientRepo.findById(id).map(c -> {
             
             // 1. VALIDAÇÃO DE EMAIL DUPLICADO
             // Se o email foi fornecido, é diferente do atual, E já existe no DB: RETORNA 400.
             if (updated.getEmail() != null && !updated.getEmail().equals(c.getEmail()) 
                 && clientRepo.existsByEmail(updated.getEmail())) {
                 
                 return ResponseEntity.badRequest().body("Email já cadastrado");
             }
             
             // 2. ATUALIZAÇÃO DOS CAMPOS (só executa se não houver erro de validação)
             c.setName(updated.getName() != null ? updated.getName() : c.getName());
             c.setEmail(updated.getEmail() != null ? updated.getEmail() : c.getEmail());
             c.setCpf(updated.getCpf() != null ? updated.getCpf() : c.getCpf());
             
             // 3. PERSISTÊNCIA: Captura o resultado de save() para o retorno
             Client savedClient = clientRepo.save(c);
             
             // 4. RETORNO DE SUCESSO
             return ResponseEntity.ok(savedClient);
             
         }).orElse(ResponseEntity.notFound().build());
     }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
