package org.example.demography;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

@Component
@ApplicationPath("/api/v1")
public class DemographyApplication extends ResourceConfig {
    public DemographyApplication() {
        register(InstanceFilter.class);
        register(org.example.demography.resource.DemographyResource.class);
        register(org.example.demography.CorsFilter.class);
    }
}
