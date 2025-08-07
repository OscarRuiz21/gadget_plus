package com.rulearning.gadget_plus.repositories;

import com.rulearning.gadget_plus.entities.RejectProductEntity;
import com.rulearning.gadget_plus.entities.RejectProductId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RejectProductsRepository extends JpaRepository<RejectProductEntity, RejectProductId> {
}
