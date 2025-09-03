package de.cgm.ecommerce.service;

import de.cgm.ecommerce.repo.view.FbtSuggestionView;

import java.util.List;
import java.util.UUID;

public interface FbtService {
    List<FbtSuggestionView> frequentlyBoughtTogether(UUID productId, int n);
}
