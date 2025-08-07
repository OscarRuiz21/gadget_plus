package com.rulearning.gadget_plus.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.batch.BatchTransactionManager;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
@Slf4j
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //@Column(name = "created_at") //optional
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime lastUpdated;

    @Column(length = 32, nullable = false)
    private String clientName;

    //@ToString.Exclude
    @OneToOne(fetch = FetchType.EAGER,
            cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id_bill", nullable = false, unique = true)
    private BillEntity bill;

    @Transient // para no mappear esto a la base de datos
    private Boolean isSaved=false;

    @OneToMany(mappedBy = "order",
            cascade = CascadeType.ALL,
            fetch = FetchType.EAGER, orphanRemoval = true)
    private List<ProductEntity> products = new ArrayList<>();

    public void addProduct(ProductEntity product) {
        this.products.add(product);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OrderEntity that = (OrderEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @PrePersist
    public void prePersist() {
        this.setCreatedAt(LocalDateTime.now());
        log.info("PrePersist {}", this.getCreatedAt().toString());
    }

    @PostPersist
    public void postPersist() {
        log.info("PostPersist {}", this.getIsSaved());
        this.setIsSaved(true);
        log.info("PostPersist {}", this.getIsSaved());
    }

    @PreUpdate
    public void preUpdate() {
        this.setLastUpdated(LocalDateTime.now());
        log.info("PreUpdate {}", this.lastUpdated.toString());
    }

    @PostUpdate
    public void postUpdate() {
        log.info("Post Update {}", this.lastUpdated.toString());
    }

    @PreRemove
    public void preRemove() {
        log.info("pre removed");
    }

    @PostRemove
    public void postRemove() {
        log.info("post removed");
    }
}

