
package com.bondforge.api;

import com.bondforge.engine.PriceElasticityResult;

import java.math.BigDecimal;

public record PriceElasticityResponse(
        BigDecimal elasticity,
        BigDecimal absoluteElasticity,
        String classification
) {

    public static PriceElasticityResponse from(
            PriceElasticityResult result
    ) {
        return new PriceElasticityResponse(
                result.elasticity(),
                result.absoluteElasticity(),
                result.classification()
        );
    }
}
