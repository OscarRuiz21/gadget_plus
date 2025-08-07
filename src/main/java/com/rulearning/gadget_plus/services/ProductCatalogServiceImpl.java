package com.rulearning.gadget_plus.services;

import com.rulearning.gadget_plus.dtos.DateEval;
import com.rulearning.gadget_plus.dtos.ReportProduct;
import com.rulearning.gadget_plus.entities.ProductCatalogEntity;
import com.rulearning.gadget_plus.repositories.ProductCatalogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional(readOnly = true)
public class ProductCatalogServiceImpl implements ProductCatalogService {

    private final ProductCatalogRepository productCatalogRepository;

    private static final int PAGE_SIZE = 5;
    private static final int MIN_PAGE_SIZE = 2;


    @Override
    public ProductCatalogEntity findById(UUID id) {
        return this.productCatalogRepository.findById(id).orElseThrow();
    }

    @Override
    public ProductCatalogEntity findByName(String name) {
        return this.productCatalogRepository.findByName(name).orElseThrow();
    }

    @Override
    public List<ProductCatalogEntity> findNameLike(String key) {
        return this.productCatalogRepository.findByNameLike(key);
    }

    @Override
    public List<ProductCatalogEntity> findNameBetween(BigDecimal min, BigDecimal max) {
        return this.productCatalogRepository.findByBetweenTwoPrices(min, max);
    }

    @Override
    public List<ProductCatalogEntity> findByCategoryId(Long id) {
        return this.productCatalogRepository.findByCategory(id);
    }

    @Override
    public List<ProductCatalogEntity> findByLaunchingDate(LocalDate date, DateEval key) {
        if (key.equals(DateEval.AFTER)){
            return this.productCatalogRepository.findByLaunchingDateAfter(date);
        }else {
            return this.productCatalogRepository.findByLaunchingDateBefore(date);
        }
    }

    @Override
    public List<ProductCatalogEntity> findByBrandAndRating(String brand, Short rating) {
        return this.productCatalogRepository.findByBrandAndRatingGreaterThan(brand, rating);
    }

    @Override
    public List<ProductCatalogEntity> findByBrandOrRating(String brand, Short rating) {
        return this.productCatalogRepository.findByBrandOrRatingGreaterThan(brand, rating);
    }

    @Override
    public List<ReportProduct> makeReport() {
        return this.productCatalogRepository.findAndMakeReport();
    }

    @Override
    public Page<ProductCatalogEntity> findAll(String field, Boolean desc, Integer page) {
        // Si field es null, asigna "name" como predeterminado
        field = (field != null) ? field : "name";

        // Configura la dirección del orden y el campo
        final var sorting = Sort.by(desc ? Sort.Direction.DESC : Sort.Direction.ASC, field);

        return this.productCatalogRepository.findAll(PageRequest.of(page, PAGE_SIZE, sorting));
    }

    @Override
    public Page<ProductCatalogEntity> findAllByBrand(String brand, Integer page) {
        return this.productCatalogRepository.findAllByBrand(brand, PageRequest.of(page, MIN_PAGE_SIZE));
    }

    @Override
    public Integer countByBrand(String brand) {
        return this.productCatalogRepository.countTotalProductsByBrandStoreProcedure(brand);
    }
}
