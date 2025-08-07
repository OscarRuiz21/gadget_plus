package com.rulearning.gadget_plus.repositories;

import com.rulearning.gadget_plus.dtos.ReportProduct;
import com.rulearning.gadget_plus.entities.ProductCatalogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductCatalogRepository extends JpaRepository<ProductCatalogEntity, UUID> {

    Optional<ProductCatalogEntity> findByName(String name);

    List<ProductCatalogEntity> findByNameLike(String key);

    @Query("FROM ProductCatalog p WHERE p.price BETWEEN :min AND :max")
    List<ProductCatalogEntity> findByBetweenTwoPrices(BigDecimal min, BigDecimal max);

    @Query("FROM ProductCatalog p LEFT JOIN FETCH p.categories c WHERE c.id = :categoryId")
    List<ProductCatalogEntity> findByCategory(Long categoryId);

    List<ProductCatalogEntity> findByLaunchingDateBefore(LocalDate date);

    List<ProductCatalogEntity> findByLaunchingDateAfter(LocalDate date);

    List<ProductCatalogEntity> findByBrandAndRatingGreaterThan(String brand, Short rating);

    List<ProductCatalogEntity> findByBrandOrRatingGreaterThan(String brand, Short rating);

    Page<ProductCatalogEntity> findAllByBrand(String brand, Pageable pageable);

    @Query("SELECT new com.rulearning.gadget_plus.dtos.ReportProduct("
            + "pc.brand,"
            + "AVG(pc.price),"
            + "SUM(pc.price)) "
            + "FROM ProductCatalog pc "
            + "GROUP BY pc.brand")
    List<ReportProduct> findAndMakeReport();

    @Procedure(procedureName = "count_total_products_by_brand", outputParameterName = "response")
    Integer countTotalProductsByBrandStoreProcedure(@Param(value = "brand") String brand);



}
