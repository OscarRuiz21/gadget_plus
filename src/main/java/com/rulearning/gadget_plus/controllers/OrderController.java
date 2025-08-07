package com.rulearning.gadget_plus.controllers;

import com.rulearning.gadget_plus.dtos.OrderDTO;
import com.rulearning.gadget_plus.services.OrdersCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping(path = "order")
@RequiredArgsConstructor
public class OrderController {
    private final OrdersCrudService ordersCrudService;

    @GetMapping(path="{id}")
    public ResponseEntity<OrderDTO> get(@PathVariable Long id){
        return ResponseEntity.ok(this.ordersCrudService.read(id));
    }
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody OrderDTO orderDTO){
        var path = "/" + this.ordersCrudService.create(orderDTO);
        return ResponseEntity.created(URI.create(path)).build();
    }

    @PutMapping(path = "{id}")
    public ResponseEntity<OrderDTO> update(@RequestBody OrderDTO orderDTO, @PathVariable Long id){
        return ResponseEntity.ok(this.ordersCrudService.update(orderDTO, id));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@RequestParam String clientName){
        this.ordersCrudService.delete(clientName);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        this.ordersCrudService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
