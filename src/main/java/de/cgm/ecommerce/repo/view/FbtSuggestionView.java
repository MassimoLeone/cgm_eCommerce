package de.cgm.ecommerce.repo.view;

import java.util.UUID;

public record FbtSuggestionView(
        UUID productId,
        String sku,
        String name,
        long frequency
) {}