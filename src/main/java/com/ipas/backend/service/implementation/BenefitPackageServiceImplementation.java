package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.BenefitPackageRequest;
import com.ipas.backend.dto.response.BenefitPackageResponse;
import com.ipas.backend.entity.Benefit;
import com.ipas.backend.entity.BenefitPackage;
import com.ipas.backend.entity.ProductTypes;
import com.ipas.backend.mapper.BenefitPackageMapper;
import com.ipas.backend.repository.BenefitPackageRepository;
import com.ipas.backend.repository.BenefitRepository;
import com.ipas.backend.repository.ProductTypeRepository;
import com.ipas.backend.service.BenefitPackageService;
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
public class BenefitPackageServiceImplementation implements BenefitPackageService {

    private final BenefitPackageRepository repository;
    private final ProductTypeRepository productTypeRepository;
    private final BenefitRepository benefitRepository;
    private final CurrentUserProvider currentUserProvider;
    private final BenefitPackageMapper benefitPackageMapper;


    @Override
    public BenefitPackageResponse create(BenefitPackageRequest benefitPackageRequest) {
        if (repository.existsByProductTypes_IdAndBenefit_IdAndName(
                UUID.fromString(benefitPackageRequest.productTypeId()),
                UUID.fromString(benefitPackageRequest.benefitId()),
                benefitPackageRequest.name()
        )) {
            throw new IllegalArgumentException("Benefit Package with the same Product Type and with same Benefit already exists");
        }
        ProductTypes productTypes = productTypeRepository.findById(UUID.fromString(benefitPackageRequest.productTypeId()))
                .orElseThrow(() -> new IllegalArgumentException("Product Types not found"));

        Benefit benefit = benefitRepository.findById(UUID.fromString(benefitPackageRequest.benefitId()))
                .orElseThrow(() -> new IllegalArgumentException("Benefit not found"));
        BenefitPackage entity = new BenefitPackage();
        entity.setCoverAmount(benefitPackageRequest.coverAmount());
        entity.setCoverPercentage(benefitPackageRequest.coverPercentage());
        entity.setCost(benefitPackageRequest.cost());
        entity.setBenefitTier(benefitPackageRequest.benefitTier());
        entity.setUserId(currentUserProvider.getUserId());
        entity.setBenefit(benefit);
        entity.setProductTypes(productTypes);
        entity.setName(benefitPackageRequest.name());
        BenefitPackage saved = repository.save(entity);
        return benefitPackageMapper.toBenefitPackageResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BenefitPackageResponse getById(String id) {
        BenefitPackage benefitPackage = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Benefit Package not found: " + id));
        return benefitPackageMapper.toBenefitPackageResponse(benefitPackage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BenefitPackageResponse> listAll() {
        return repository.findAllBenefitPackageByUser(currentUserProvider.getUserId()).stream().map(benefitPackageMapper::toBenefitPackageResponse).toList();
    }

    @Override
    @Transactional
    public BenefitPackageResponse update(String id, BenefitPackageRequest request) {
        BenefitPackage benefitPackage = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Benefit Package not found: " + id));
        ProductTypes productTypes = productTypeRepository.findById(UUID.fromString(request.productTypeId()))
                .orElseThrow(() -> new IllegalArgumentException("Product Types not found"));

        Benefit benefit = benefitRepository.findById(UUID.fromString(request.benefitId()))
                .orElseThrow(() -> new IllegalArgumentException("Benefit not found"));
        // if name changed, check uniqueness
        if (!benefitPackage.getName().equals(request.name()) && repository.existsByName(
                request.name()
        )) {
            throw new IllegalArgumentException("Benefit Package with the same name already exists");
        }
        benefitPackage.setCoverAmount(request.coverAmount());
        benefitPackage.setCoverPercentage(request.coverPercentage());
        benefitPackage.setCost(request.cost());
        benefitPackage.setBenefitTier(request.benefitTier());
        benefitPackage.setUserId(currentUserProvider.getUserId());
        benefitPackage.setBenefit(benefit);
        benefitPackage.setProductTypes(productTypes);
        BenefitPackage updated = repository.save(benefitPackage);
        return benefitPackageMapper.toBenefitPackageResponse(updated);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Benefit Package not found: " + id);
        }
        repository.deleteById(uuid);
    }
}
