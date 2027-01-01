package com.trendycart.ecom_inventory_service.monitoring;

import com.trendycart.ecom_inventory_service.repository.InventoryRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DatabaseMonitoringService implements HealthIndicator {

    private final InventoryRepository inventoryRepository;

    private final String DATABASE_NAME = "H2 DB";

    private volatile Health currentHealth = Health.unknown()
            .withDetail("message", "Health check not yet done!")
            .build();

    public DatabaseMonitoringService(InventoryRepository inventoryRepository){
        this.inventoryRepository = inventoryRepository;
    }
    @Override
    public @Nullable Health health() {
        return currentHealth;
    }

    public void checkDatabaseHealth(){
        try {
            boolean isDatabaseHealthy =
                    inventoryRepository.dbHealthCheck() == 1;

            if (isDatabaseHealthy) {
                currentHealth = Health.up()
                        .withDetail(DATABASE_NAME, "is up and running!")
                        .withDetail("lastChecked", Instant.now())
                        .build();
            } else {
                currentHealth = Health.down()
                        .withDetail(DATABASE_NAME, "is down!")
                        .withDetail("lastChecked", Instant.now())
                        .build();
            }

        } catch (Exception ex) {
            currentHealth = Health.down()
                    .withDetail(DATABASE_NAME, "Database connectivity failed")
                    .withDetail("lastChecked", Instant.now())
                    .build();
        }
    }
}
