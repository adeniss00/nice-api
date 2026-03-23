package com.matawan.nice_api.model.dto.request;

import com.matawan.nice_api.model.entity.Position;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlayerRequestDTO {
    @NotBlank
    private String name;

    @NotNull
    private Position position;

    @NotNull
    private int numero;

    @NotNull
    @DecimalMin("1")
    private BigDecimal coutAcquisition;
}
