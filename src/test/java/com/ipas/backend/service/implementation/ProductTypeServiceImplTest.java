package com.ipas.backend.service.implementation;


import com.ipas.backend.dto.request.ProductTypeRequest;
import com.ipas.backend.dto.response.ProductTypeResponse;
import com.ipas.backend.entity.ProductTypes;
import com.ipas.backend.mapper.MapperIPas;
import com.ipas.backend.repository.ProductTypeRepository;
import com.ipas.backend.util.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductTypeServiceImplTest {

    @Mock
    private ProductTypeRepository repository;

    @Mock
    private MapperIPas mapperIPas;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private ProductTypeServiceImpl service;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        lenient().when(currentUserProvider.getUserId()).thenReturn(String.valueOf(userId));
    }

    @Test
    @DisplayName("Should create product type successfully")
    void testCreateSuccess() {
        ProductTypeRequest request = new ProductTypeRequest("Electronics", "All electronic items");
        ProductTypes savedEntity = new ProductTypes();
        savedEntity.setId(UUID.randomUUID());
        savedEntity.setName("Electronics");
        savedEntity.setDescription("All electronic items");
        savedEntity.setUserId(String.valueOf(userId));

        when(repository.existsByName("Electronics")).thenReturn(false);
        when(repository.save(any(ProductTypes.class))).thenReturn(savedEntity);

        ProductTypeResponse response = new ProductTypeResponse(savedEntity.getId(), "Electronics", "All electronic items");
        when(mapperIPas.toResponseProductType(savedEntity)).thenReturn(response);

        ProductTypeResponse result = service.create(request);

        assertNotNull(result);
        assertEquals("Electronics", result.getName());
        verify(repository).existsByName("Electronics");
        verify(repository).save(any(ProductTypes.class));
    }

    @Test
    @DisplayName("Should throw exception when product type already exists")
    void testCreateNameExists() {
        ProductTypeRequest request = new ProductTypeRequest("Electronics", "Duplicate name");

        when(repository.existsByName("Electronics")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.create(request));

        assertEquals("Product type with the same name already exists", exception.getMessage());
        verify(repository, never()).save(any(ProductTypes.class));
    }

    @Test
    @DisplayName("Should allow null description and still create")
    void testCreateWithNullDescription() {
        ProductTypeRequest request = new ProductTypeRequest("Furniture", null);
        ProductTypes savedEntity = new ProductTypes();
        savedEntity.setId(UUID.randomUUID());
        savedEntity.setName("Furniture");
        savedEntity.setDescription(null);
        savedEntity.setUserId(String.valueOf(userId));

        when(repository.existsByName("Furniture")).thenReturn(false);
        when(repository.save(any(ProductTypes.class))).thenReturn(savedEntity);
        when(mapperIPas.toResponseProductType(savedEntity)).thenReturn(
                new ProductTypeResponse(savedEntity.getId(), "Furniture", null));

        ProductTypeResponse response = service.create(request);

        assertNotNull(response);
        assertEquals("Furniture", response.getName());
    }

    @Test
    @DisplayName("Should update product type successfully when name unchanged")
    void testUpdateSuccessNameUnchanged() {
        UUID id = UUID.randomUUID();
        ProductTypes existing = new ProductTypes();
        existing.setId(id);
        existing.setName("Electronics");
        existing.setDescription("Old description");
        existing.setUserId(String.valueOf(userId));

        ProductTypeRequest request = new ProductTypeRequest("Electronics", "Updated description");

        when(repository.findByIdAndUserId(id, String.valueOf(userId))).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        when(mapperIPas.toResponseProductType(existing))
                .thenReturn(new ProductTypeResponse(id, "Electronics", "Updated description"));

        ProductTypeResponse response = service.update(id.toString(), request);

        assertNotNull(response);
        assertEquals("Electronics", response.getName());
        assertEquals("Updated description", response.getDescription());
        verify(repository, never()).existsByName(anyString()); // Name unchanged, no uniqueness check
        verify(repository).save(existing);
    }

    @Test
    @DisplayName("Should update product type successfully when name changed and unique")
    void testUpdateSuccessNameChangedUnique() {
        UUID id = UUID.randomUUID();
        ProductTypes existing = new ProductTypes();
        existing.setId(id);
        existing.setName("Electronics");
        existing.setDescription("Old description");
        existing.setUserId(String.valueOf(userId));

        ProductTypeRequest request = new ProductTypeRequest("NewName", "Updated description");

        when(repository.findByIdAndUserId(id, String.valueOf(userId))).thenReturn(Optional.of(existing));
        when(repository.existsByName("NewName")).thenReturn(false);
        when(repository.save(existing)).thenReturn(existing);
        when(mapperIPas.toResponseProductType(existing))
                .thenReturn(new ProductTypeResponse(id, "NewName", "Updated description"));

        ProductTypeResponse response = service.update(id.toString(), request);

        assertNotNull(response);
        assertEquals("NewName", response.getName());
        assertEquals("Updated description", response.getDescription());
        verify(repository).existsByName("NewName");
        verify(repository).save(existing);
    }

    @Test
    @DisplayName("Should throw exception when product type not found")
    void testUpdateNotFound() {
        UUID id = UUID.randomUUID();
        ProductTypeRequest request = new ProductTypeRequest("UpdatedName", "Description");

        when(repository.findByIdAndUserId(id, String.valueOf(userId))).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.update(id.toString(), request));

        assertTrue(exception.getMessage().contains("Product type not found"));
        verify(repository, never()).save(any(ProductTypes.class));
    }

    @Test
    @DisplayName("Should throw exception when name changed and already exists")
    void testUpdateNameConflict() {
        UUID id = UUID.randomUUID();
        ProductTypes existing = new ProductTypes();
        existing.setId(id);
        existing.setName("Electronics");
        existing.setDescription("Old description");
        existing.setUserId(String.valueOf(userId));

        ProductTypeRequest request = new ProductTypeRequest("Books", "Updated description");

        when(repository.findByIdAndUserId(id, String.valueOf(userId))).thenReturn(Optional.of(existing));
        when(repository.existsByName("Books")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.update(id.toString(), request));

        assertEquals("Product type with the same name already exists", exception.getMessage());
        verify(repository, never()).save(any(ProductTypes.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "invalid-uuid", "12345"})
    @DisplayName("Should throw exception for invalid UUID format")
    void testUpdateInvalidUUID(String invalidId) {
        ProductTypeRequest request = new ProductTypeRequest("NewName", "Description");
        assertThrows(IllegalArgumentException.class, () -> service.update(invalidId, request));
    }

    @Test
    @DisplayName("Should throw exception when currentUserProvider returns null")
    void testUpdateWithNullUserId() {
        when(currentUserProvider.getUserId()).thenReturn(null);

        UUID id = UUID.randomUUID();
        ProductTypeRequest request = new ProductTypeRequest("NewName", "Description");

        assertThrows(IllegalArgumentException.class, () -> service.update(id.toString(), request));
    }

    @Test
    @DisplayName("Should delete product type successfully")
    void testDeleteSuccess() {
        UUID id = UUID.randomUUID();

        when(repository.existsByIdAndUserId(id, String.valueOf(userId))).thenReturn(true);

        assertDoesNotThrow(() -> service.delete(id.toString()));

        verify(repository).existsByIdAndUserId(id, String.valueOf(userId));
        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("Should throw exception when product type not found")
    void testDeleteNotFound() {
        UUID id = UUID.randomUUID();

        when(repository.existsByIdAndUserId(id, String.valueOf(userId))).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.delete(id.toString()));

        assertTrue(exception.getMessage().contains("Product type not found"));
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "invalid-uuid", "12345"})
    @DisplayName("Should throw exception for invalid UUID format")
    void testDeleteInvalidUUID(String invalidId) {
        assertThrows(IllegalArgumentException.class, () -> service.delete(invalidId));
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw exception when currentUserProvider returns null")
    void testDeleteWithNullUserId() {
        when(currentUserProvider.getUserId()).thenReturn(null);

        UUID id = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> service.delete(id.toString()));
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should return product type successfully")
    void testGetByIdSuccess() {
        UUID id = UUID.randomUUID();
        ProductTypes entity = new ProductTypes();
        entity.setId(id);
        entity.setName("Gadgets");
        entity.setDescription("Tech gadgets");
        entity.setUserId(String.valueOf(userId));

        when(repository.findByIdAndUserId(id, String.valueOf(userId))).thenReturn(Optional.of(entity));
        when(mapperIPas.toResponseProductType(entity)).thenReturn(
                new ProductTypeResponse(id, "Gadgets", "Tech gadgets"));

        ProductTypeResponse response = service.getById(id.toString());

        assertNotNull(response);
        assertEquals("Gadgets", response.getName());
    }

    @Test
    @DisplayName("Should throw exception when product type not found")
    void testGetByIdNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndUserId(id, String.valueOf(userId))).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.getById(id.toString()));

        assertTrue(exception.getMessage().contains("Product type not found"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "invalid-uuid", "12345"})
    @DisplayName("Should throw exception for invalid UUID format")
    void testGetByIdInvalidUUID(String invalidId) {
        assertThrows(IllegalArgumentException.class, () -> service.getById(invalidId));
    }

    @Test
    @DisplayName("Should return empty list when no product types found")
    void testListAllEmpty() {
        when(repository.findByUserId(String.valueOf(userId))).thenReturn(Collections.emptyList());

        List<ProductTypeResponse> result = service.listAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return multiple product types")
    void testListAllNonEmpty() {
        ProductTypes entity1 = new ProductTypes();
        entity1.setId(UUID.randomUUID());
        entity1.setName("Clothing");
        entity1.setDescription("Fashion wear");
        entity1.setUserId(String.valueOf(userId));

        ProductTypes entity2 = new ProductTypes();
        entity2.setId(UUID.randomUUID());
        entity2.setName("Shoes");
        entity2.setDescription("Footwear");
        entity2.setUserId(String.valueOf(userId));

        ProductTypes entity3 = new ProductTypes();
        entity2.setId(UUID.randomUUID());
        entity2.setName("T-Shirt");
        entity2.setDescription("Mensware");
        entity2.setUserId(String.valueOf(userId));

        when(repository.findByUserId(String.valueOf(userId))).thenReturn(Arrays.asList(entity1, entity2, entity3));

        when(mapperIPas.toResponseProductType(entity1))
                .thenReturn(new ProductTypeResponse(entity1.getId(), "Clothing", "Fashion wear"));
        when(mapperIPas.toResponseProductType(entity2))
                .thenReturn(new ProductTypeResponse(entity2.getId(), "Shoes", "Footwear"));
        when(mapperIPas.toResponseProductType(entity3))
                .thenReturn(new ProductTypeResponse(entity3.getId(), "T-Shirt", "Mensware"));

        List<ProductTypeResponse> result = service.listAll();

        assertNotNull(result);
        assertEquals(3, result.size());
    }
}

