package com.app.llmGateway.repository;

import com.app.llmGateway.entity.ModelPricing;
import com.app.llmGateway.types.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModelPricingRepository extends JpaRepository<ModelPricing, Long> {
    ModelPricing findByProviderAndModelName(Provider provider, String modelName);
}
