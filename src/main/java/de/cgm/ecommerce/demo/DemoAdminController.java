package de.cgm.ecommerce.demo;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Demo-only admin endpoints to reset and reinitialize data.
 * Protected by Basic Auth (ADMIN) and a confirmation header.
 *
 * @Profile("demo") prevents it from appearing in production.
 */
@RestController
@RequestMapping("/api/demo")
@Profile("demo")
public class DemoAdminController
{
    private final DemoDataService demo;
    private static final String YES = "YES";

    public DemoAdminController(DemoDataService demo) { this.demo = demo; }

    @PostMapping("/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void reset(@RequestParam(defaultValue = "false") boolean reseed, @RequestHeader(name = "X-Demo-Reset-Confirm") String confirm)
    {

        if (!"YES".equalsIgnoreCase(confirm))
        {
            throw new IllegalArgumentException(String.format("Missing or incorrect confirmation header X-Demo-Reset-Confirm: %s", YES));
        }
        demo.reset();

        if(reseed)
        {
            demo.seed();
        }
    }
}
