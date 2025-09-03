package de.cgm.ecommerce.api;

import de.cgm.ecommerce.repo.view.FbtSuggestionView;
import de.cgm.ecommerce.service.FbtService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class FbtController {
    private final FbtService fbt;

    public FbtController(FbtService fbt) { this.fbt = fbt; }

    @GetMapping("/{id}/fbt")
    public List<FbtSuggestionView> fbt(@PathVariable("id") UUID productId,
                                       @RequestParam(name="n", defaultValue="3") int n) {
        return fbt.frequentlyBoughtTogether(productId, n);
    }
}