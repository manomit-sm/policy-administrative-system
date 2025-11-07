package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.BenefitRequest;
import com.ipas.backend.dto.response.BenefitResponse;
import com.ipas.backend.entity.Benefit;
import com.ipas.backend.entity.ProductTypes;
import com.ipas.backend.mapper.MapperIPas;
import com.ipas.backend.repository.BenefitRepository;
import com.ipas.backend.service.BenefitService;
import com.ipas.backend.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class BenefitServiceImplementation implements BenefitService {

    private final BenefitRepository repository;
    private final CurrentUserProvider currentUserProvider;
    private final MapperIPas mapperIPas;


    @Override
    public BenefitResponse create(BenefitRequest benefitRequest) {
        if (repository.existsByName(benefitRequest.name())) {
            throw new IllegalArgumentException("Benefit with the same name already exists");
        }
        Benefit entity = new Benefit();
        entity.setName(benefitRequest.name());
        entity.setDescription(benefitRequest.description());
        entity.setUserId(currentUserProvider.getUserId());
        Benefit saved = repository.save(entity);
        return mapperIPas.toResponseBenefit(saved);
    }

    @Override
    public BenefitResponse getById(String id) {
        Benefit benefit = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Benefit not found: " + id));
        return mapperIPas.toResponseBenefit(benefit);
    }

    @Override
    public List<BenefitResponse> listAll() {
        return repository.findByUserId(currentUserProvider.getUserId()).stream().map(mapperIPas::toResponseBenefit).toList();
    }

    @Override
    public BenefitResponse update(String id, BenefitRequest request) {
        Benefit benefit = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Benefit not found: " + id));
        // if name changed, check uniqueness
        if (!benefit.getName().equals(request.name()) && repository.existsByName(request.name())) {
            throw new IllegalArgumentException("Benefit with the same name already exists");
        }
        benefit.setName(request.name());
        benefit.setDescription(request.description());
        Benefit saved = repository.save(benefit);
        return mapperIPas.toResponseBenefit(saved);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Benefit not found: " + id);
        }
        repository.deleteById(uuid);
    }
}
