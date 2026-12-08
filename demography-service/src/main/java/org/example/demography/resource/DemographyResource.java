package org.example.demography.resource;

import org.springframework.beans.factory.annotation.Autowired;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.example.demography.service.DemographyService;

@org.springframework.stereotype.Component
@Path("/demography")
@Produces(MediaType.APPLICATION_JSON)
public class DemographyResource {
    @Autowired
    private DemographyService demographyService;

    @GET
    @Path("/hair-color/{hair-color}/percentage")
    public Response hairColorPercentage(@PathParam("hair-color") String hairColor) {
        return Response.ok(demographyService.hairColorPercentage(hairColor)).build();
    }

    @GET
    @Path("/eye-color/{eye-color}/percentage")
    public Response eyeColorPercentage(@PathParam("eye-color") String eyeColor) {
        return Response.ok(demographyService.eyeColorPercentage(eyeColor)).build();
    }
}
