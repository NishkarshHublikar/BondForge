
package com.bondforge.engine;

import java.math.BigDecimal;

public record PriceElasticityResult(
        BigDecimal elasticity,
        BigDecimal absoluteElasticity,
        String classification
) {
}
