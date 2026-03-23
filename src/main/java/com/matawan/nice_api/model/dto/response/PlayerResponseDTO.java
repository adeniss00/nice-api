package com.matawan.nice_api.model.dto.response;

import com.matawan.nice_api.model.entity.Position;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlayerResponseDTO {
    private Long id;

    private String name;

    private Position position;

    private int numero;

    private BigDecimal coutAcquisition;
}
