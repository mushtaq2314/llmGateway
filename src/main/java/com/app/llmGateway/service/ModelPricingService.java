package com.app.llmGateway.service;

import com.app.llmGateway.entity.ModelPricing;
import com.app.llmGateway.exception.ProviderException;
import com.app.llmGateway.repository.ModelPricingRepository;
import com.app.llmGateway.types.Provider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ModelPricingService {
    private final ModelPricingRepository modelPricingRepository;

    public BigDecimal getInputPricingByProviderAndModelName(Provider provider, String modelName) {
        ModelPricing modelPricing = modelPricingRepository.findByProviderAndModelName(provider, modelName);
        if (modelPricing == null) throw  new ProviderException(HttpStatus.NOT_FOUND, "MODEL_NOT_FOUND", "Requested model was not found in the pricing registry!", null);

        return modelPricing.getInputCostPerMillion();
    }

    public BigDecimal getCachedInputPricingByProviderAndModelName(Provider provider, String modelName) {
        ModelPricing modelPricing = modelPricingRepository.findByProviderAndModelName(provider, modelName);
        if (modelPricing == null) throw  new ProviderException(HttpStatus.NOT_FOUND, "MODEL_NOT_FOUND", "Requested model was not found in the pricing registry!", null);

        return modelPricing.getCachedInputCostPerMillion();
    }

    public BigDecimal getOutputPricingByProviderAndModelName(Provider provider, String modelName) {
        ModelPricing modelPricing = modelPricingRepository.findByProviderAndModelName(provider, modelName);
        if (modelPricing == null) throw  new ProviderException(HttpStatus.NOT_FOUND, "MODEL_NOT_FOUND", "Requested model was not found in the pricing registry!", null);

        return modelPricing.getOutputCostPerMillion();
    }
}
