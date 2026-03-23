package com.matawan.nice_api.model.dto.request;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TeamRequestDTO {
    @NotBlank
    private String teamName;

    @NotBlank
    private String acronym;

    @NotNull @DecimalMin("1")
    private BigDecimal budgetInitial;

    private List<PlayerRequestDTO> players;
}
