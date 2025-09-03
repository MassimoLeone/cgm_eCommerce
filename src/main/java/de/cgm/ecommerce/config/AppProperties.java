// src/main/java/de/cgm/ecommerce/config/AppProperties.java
package de.cgm.ecommerce.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties for FBT-tenant-weighting.
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Fbt fbt = new Fbt();
    public Fbt getFbt() { return fbt; }
    public void setFbt(Fbt fbt) { this.fbt = fbt; }

    public static class Fbt {
        public enum Scope { TENANT, GLOBAL, HYBRID }
        private Scope scope = Scope.TENANT;
        private double tenantWeight = 0.7;
        private double globalWeight = 0.3;

        public Scope getScope() { return scope; }
        public void setScope(Scope scope) { this.scope = scope; }
        public double getTenantWeight() { return tenantWeight; }
        public void setTenantWeight(double tenantWeight) { this.tenantWeight = tenantWeight; }
        public double getGlobalWeight() { return globalWeight; }
        public void setGlobalWeight(double globalWeight) { this.globalWeight = globalWeight; }
    }
}