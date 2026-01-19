package com.test.technical.ms_products.service;

import com.test.technical.ms_products.exception.NotFoundException;
import com.test.technical.ms_products.persistence.entity.ProductEntity;
import com.test.technical.ms_products.persistence.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repo;

    @InjectMocks
    private ProductService service;

    @Test
    void create_shouldSaveProduct() {
        when(repo.save(any(ProductEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductEntity saved = service.create("Mouse", new BigDecimal("120000.00"));

        assertNotNull(saved.getId());
        assertEquals("Mouse", saved.getName());
        assertEquals(new BigDecimal("120000.00"), saved.getPrice());

        ArgumentCaptor<ProductEntity> captor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(repo).save(captor.capture());
        assertEquals("Mouse", captor.getValue().getName());
        assertEquals(new BigDecimal("120000.00"), captor.getValue().getPrice());
        assertNotNull(captor.getValue().getId());
    }

    @Test
    void update_shouldUpdateOnlyProvidedFields() {
        UUID id = UUID.randomUUID();
        ProductEntity existing = new ProductEntity(id, "Old", new BigDecimal("10.00"));

        when(repo.findById(id)).thenReturn(Optional.of(existing));
        when(repo.save(any(ProductEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductEntity updated = service.update(id, "New", null);

        assertEquals("New", updated.getName());
        assertEquals(new BigDecimal("10.00"), updated.getPrice());

        verify(repo).findById(id);
        verify(repo).save(existing);
    }

    @Test
    void getById_whenNotFound_shouldThrow() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.getById(id));
        assertEquals("Product not found", ex.getMessage());

        verify(repo).findById(id);
        verifyNoMoreInteractions(repo);
    }

    @Test
    void delete_whenNotFound_shouldThrow() {
        UUID id = UUID.randomUUID();
        when(repo.existsById(id)).thenReturn(false);

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.delete(id));
        assertEquals("Product not found", ex.getMessage());

        verify(repo).existsById(id);
        verify(repo, never()).deleteById(any());
    }

    @Test
    void delete_whenExists_shouldDelete() {
        UUID id = UUID.randomUUID();
        when(repo.existsById(id)).thenReturn(true);

        assertDoesNotThrow(() -> service.delete(id));

        verify(repo).existsById(id);
        verify(repo).deleteById(id);
    }
}