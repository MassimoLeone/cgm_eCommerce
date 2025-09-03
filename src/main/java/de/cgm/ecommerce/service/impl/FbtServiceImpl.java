package de.cgm.ecommerce.service.impl;

import de.cgm.ecommerce.config.AppProperties;
import de.cgm.ecommerce.repo.OrderItemRepository;
import de.cgm.ecommerce.repo.view.FbtSuggestionView;
import de.cgm.ecommerce.service.FbtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Frequently Bought Together (FBT)
 */
@Service
public class FbtServiceImpl implements FbtService {
    private static final Logger LOG = LoggerFactory.getLogger(FbtServiceImpl.class);

    private final OrderItemRepository orderItems;
    private final AppProperties app;

    public FbtServiceImpl(OrderItemRepository orderItems, AppProperties app)
    {
        this.orderItems = orderItems;
        this.app = app;
    }

    /**
     * Returns human-friendly FBT suggestions (includes sku and name) to make
     * evaluator demos readable without looking up UUIDs separately.
     *
     * Scope is configurable: TENANT, GLOBAL, HYBRID.
     */
    @Override
    public List<FbtSuggestionView> frequentlyBoughtTogether(final UUID productId, int n) {
        LOG.debug("FBT request productId={} topN={}", productId, n);

        var scope = app.getFbt().getScope();

        if (scope == AppProperties.Fbt.Scope.GLOBAL || scope == AppProperties.Fbt.Scope.TENANT) {
            var list = (scope == AppProperties.Fbt.Scope.GLOBAL)
                       ? orderItems.findFbtGlobal(productId)
                       : orderItems.findFbtForTenant(productId /*, tenantId */);
            return list.stream().limit(n).toList();
        }

        // HYBRID: weighted blend (tenant/global)
        var tWeight = app.getFbt().getTenantWeight();
        var gWeight = app.getFbt().getGlobalWeight();
        var tenant = orderItems.findFbtForTenant(productId /*, tenantId */);
        var global = orderItems.findFbtGlobal(productId);

        Map<UUID, Double> scores = new HashMap<>();
        Map<UUID, FbtSuggestionView> meta = new HashMap<>();
        tenant.forEach(v ->
                       { scores.merge(v.productId(), v.frequency() * tWeight, Double::sum); meta.putIfAbsent(v.productId(), v);});
        global.forEach(v ->
                       { scores.merge(v.productId(), v.frequency() * gWeight, Double::sum); meta.putIfAbsent(v.productId(), v);});

        return scores.entrySet().stream()
                     .sorted(Comparator.<Map.Entry<UUID, Double>>comparingDouble(Map.Entry::getValue).reversed()
                                       .thenComparing(e -> e.getKey()))
                     .limit(n)
                     .map(e -> {
                         var v = meta.get(e.getKey());
                         return new FbtSuggestionView(v.productId(), v.sku(), v.name(), v.frequency());
                     })
                     .collect(Collectors.toList());
    }
}
