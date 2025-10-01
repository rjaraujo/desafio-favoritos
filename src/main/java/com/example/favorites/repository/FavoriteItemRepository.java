package com.example.favorites.repository;

import com.example.favorites.entity.FavoriteItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteItemRepository extends JpaRepository<FavoriteItem, Long> {
    
    //MÉTODO PARA A CONSULTA
    Optional<FavoriteItem> findByClientIdAndIsbn(Long clientId, String isbn); 
    
    boolean existsByClientIdAndIsbn(Long clientId, String isbn);
    void deleteByClientIdAndIsbn(Long clientId, String isbn);

	List<FavoriteItem> findByClientId(Long clientId);

}