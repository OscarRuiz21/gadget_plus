package com.rulearning.gadget_plus.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "reject_products")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
@IdClass(RejectProductId.class)
public class RejectProductEntity {
    @Id
    private String productName;
    @Id
    private String brandName;
    private Integer quantity;
}
