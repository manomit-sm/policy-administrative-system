package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.ProductTypeRequest;
import com.ipas.backend.dto.response.ProductTypeResponse;
import com.ipas.backend.entity.ProductTypes;
import com.ipas.backend.mapper.MapperIPas;
import com.ipas.backend.repository.ProductTypeRepository;
import com.ipas.backend.service.ProductTypeService;
import com.ipas.backend.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductTypeServiceImpl implements ProductTypeService {

    private final ProductTypeRepository repository;

    private final MapperIPas mapperIPas;

    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    public ProductTypeResponse create(ProductTypeRequest request) {
        if (repository.existsByName(request.name())) {
            throw new IllegalArgumentException("Product type with the same name already exists");
        }
        ProductTypes entity = new ProductTypes();
        entity.setName(request.name());
        entity.setDescription(request.description());
        entity.setUserId(currentUserProvider.getUserId());
        ProductTypes saved = repository.save(entity);
        return mapperIPas.toResponseProductType(saved);
    }

    @Override
    public ProductTypeResponse getById(String id) {
        ProductTypes p = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Product type not found: " + id));
        return mapperIPas.toResponseProductType(p);
    }

    @Override
    public List<ProductTypeResponse> listAll() {
        return repository.findByUserId(currentUserProvider.getUserId()).stream().map(mapperIPas::toResponseProductType).toList();
    }

    @Override
    public ProductTypeResponse update(String id, ProductTypeRequest request) {
        ProductTypes p = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Product type not found: " + id));
        // if name changed, check uniqueness
        if (!p.getName().equals(request.name()) && repository.existsByName(request.name())) {
            throw new IllegalArgumentException("Product type with the same name already exists");
        }
        p.setName(request.name());
        p.setDescription(request.description());
        ProductTypes saved = repository.save(p);
        return mapperIPas.toResponseProductType(saved);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Product type not found: " + id);
        }
        repository.deleteById(uuid);
    }

}
