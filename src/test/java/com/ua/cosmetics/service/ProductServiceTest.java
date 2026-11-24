package com.ua.cosmetics.service;

import com.ua.cosmetics.domain.Product;
import com.ua.cosmetics.exception.ProductNotFoundException;
import com.ua.cosmetics.repository.ProductRepository;
import com.ua.cosmetics.web.dto.ProductRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Юніт-тести сервісу: репозиторій підмінено моком. */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repository;

    @InjectMocks
    ProductService service;

    private final Product cream = new Product(1L, "Крем", "Nivea", "Обличчя", new BigDecimal("100"), null);
    private final ProductRequest request = new ProductRequest("Крем", "Nivea", "Обличчя", new BigDecimal("100"), null);

    @Test
    void findAllWithoutCategoryReturnsAll() {
        when(repository.findAll()).thenReturn(List.of(cream));
        assertThat(service.findAll(null)).hasSize(1);
    }

    @Test
    void findAllWithCategoryUsesFilter() {
        when(repository.findByCategory("Обличчя")).thenReturn(List.of(cream));
        assertThat(service.findAll("Обличчя")).extracting("name").containsExactly("Крем");
    }

    @Test
    void findByIdReturnsProduct() {
        when(repository.findById(1L)).thenReturn(Optional.of(cream));
        assertThat(service.findById(1L).brand()).isEqualTo("Nivea");
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(9L)).isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void createSavesProduct() {
        when(repository.save(any())).thenReturn(cream);
        assertThat(service.create(request).id()).isEqualTo(1L);
    }

    @Test
    void updateMissingDoesNotSave() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(9L, request)).isInstanceOf(ProductNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteMissingThrows() {
        when(repository.deleteById(9L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(9L)).isInstanceOf(ProductNotFoundException.class);
    }
}
