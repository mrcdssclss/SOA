package org.example;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

@Component
@ApplicationPath("/api/v1")
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        register(InstanceFilter.class);
        register(org.example.resource.PersonResource.class);
        register(org.example.resource.HelloResource.class);
    }
}
