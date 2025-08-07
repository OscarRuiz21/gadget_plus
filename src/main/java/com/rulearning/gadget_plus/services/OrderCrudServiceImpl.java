package com.rulearning.gadget_plus.services;

import com.rulearning.gadget_plus.dtos.BillDTO;
import com.rulearning.gadget_plus.dtos.OrderDTO;
import com.rulearning.gadget_plus.dtos.ProductsDTO;
import com.rulearning.gadget_plus.entities.BillEntity;
import com.rulearning.gadget_plus.entities.OrderEntity;
import com.rulearning.gadget_plus.entities.ProductEntity;
import com.rulearning.gadget_plus.repositories.OrderRepository;
import com.rulearning.gadget_plus.repositories.ProductCatalogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
//@Transactional(readOnly = true)
@Transactional
public class OrderCrudServiceImpl implements OrdersCrudService {

    private final OrderRepository orderRepository;
    private final ProductCatalogRepository productCatalogRepository;

    @Override
    public String create(OrderDTO order) {
        final var toInsert = this.mapOrderFromDto(order);
        return this.orderRepository.save(toInsert).getId().toString();
    }

    @Override
    public OrderDTO read(Long id) {
        return this.mapOrderFromEntity(this.orderRepository.findById(id).orElseThrow());
    }

    @Override
    public OrderDTO update(OrderDTO order, Long id) {
        final var toUpdate = this.orderRepository.findById(id).orElseThrow();
        toUpdate.setClientName(order.getClientName());
        toUpdate.getBill().setClientRfc(order.getBill().getClientRfc());
        return this.mapOrderFromEntity(this.orderRepository.save(toUpdate));
    }

    @Override
    public void delete(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
        }else{
            throw new IllegalArgumentException("Client not exist with id: " + id);
        }
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void delete(String clientName) {
        if (orderRepository.existsByClientName(clientName)) {
            orderRepository.deleteByClientName(clientName);
        }else{
            throw new IllegalArgumentException("Client not exist with name: " + clientName);
        }

    }

    private OrderDTO mapOrderFromEntity(OrderEntity orderEntity) {
        final var modelMapper = new ModelMapper();
        modelMapper
                .typeMap(ProductEntity.class, ProductsDTO.class)
                .addMappings(mapper -> mapper.map(
                        entity -> entity.getCatalog().getName(), ProductsDTO::setName));

        return modelMapper.map(orderEntity, OrderDTO.class);
    }

    final BigDecimal getAndSetProductsAndTotal(List<ProductsDTO> productsDto, OrderEntity orderEntity) {

        var total = new AtomicReference<>(BigDecimal.ZERO);

        productsDto.forEach(product -> {
            log.info("AQUIII Product {}", product);
            final var productFromCatalog = this.productCatalogRepository.findByName(product.getName()).orElseThrow();

            total.updateAndGet(bigDecimal -> bigDecimal.add(productFromCatalog.getPrice()));

            log.info("AQUIII!!!!  Product from catalog {}", productFromCatalog);

            final var productEntity = ProductEntity
                    .builder()
                    .quantity(product.getQuantity())
                    .catalog(productFromCatalog)
                    .build();

            log.info("AQUIIII X2 Product entity {}", productEntity);

            orderEntity.addProduct(productEntity);
            log.info("AQUIIII X3 Product entity {}", orderEntity);
            productEntity.setOrder(orderEntity);
            log.info("AQUIIII X4 Product entity {}", productEntity);
        });

        return total.get();
    }

    private OrderEntity mapOrderFromDto(OrderDTO orderDTO) {
        final var orderResponse = new OrderEntity();

        final var modelMapper = new ModelMapper();
        modelMapper
                .typeMap(BillDTO.class, BillEntity.class)
                .addMappings(mapper -> mapper.map(
                        BillDTO::getIdBill, BillEntity::setId));

        log.info("Before {}", orderResponse);

        modelMapper.map(orderDTO, orderResponse);
        log.info("After {} with products {}", orderResponse, orderDTO.getProducts());
        final var total = this.getAndSetProductsAndTotal(orderDTO.getProducts(), orderResponse);

        log.info("After with products{}", orderResponse);
        orderResponse.getBill().setTotalAmount(total);

        return orderResponse;
    }
}
