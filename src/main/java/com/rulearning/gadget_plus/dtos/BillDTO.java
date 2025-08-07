package com.rulearning.gadget_plus.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BillDTO {
    private String idBill;
    private String clientRfc;
    private BigDecimal amount;
    @JsonIgnore
    private OrderDTO orderDTO;

}
