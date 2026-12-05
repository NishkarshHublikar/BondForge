
package com.bondforge.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PriceElasticityRequest(

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal price1,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal quantity1,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal price2,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal quantity2

) {
}
