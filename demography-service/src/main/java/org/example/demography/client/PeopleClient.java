package org.example.demography.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.Response;

import javax.net.ssl.SSLContext;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class PeopleClient {
    @Value("${people.service.url}")
    private String peopleUrl;

    private static final int PAGE_SIZE = 20;

    public double hairColorPercentage(String color) {
        List<JsonObject> people = getAllPeople();
        if (people.isEmpty()) {
            return 0.0;
        }
        long matching = people.stream()
                .filter(person -> color.equals(person.getString("hairColor", "")))
                .count();
        return matching * 100.0 / people.size();
    }

    public double eyeColorPercentage(String color) {
        List<JsonObject> people = getAllPeople();
        if (people.isEmpty()) {
            return 0.0;
        }
        long matching = people.stream()
                .filter(person -> color.equals(person.getString("eyeColor", "")))
                .count();
        return matching * 100.0 / people.size();
    }

    private List<JsonObject> getAllPeople() {
        List<JsonObject> people = new ArrayList<>();
        Client client = ClientBuilder.newBuilder()
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .sslContext(buildSslContext())
                .build();
        try {
            int page = 0;
            while (true) {
                try (Response response = client.target(peopleUrl)
                        .queryParam("page", page)
                        .queryParam("pageSize", PAGE_SIZE)
                        .request()
                        .get()) {
                    if (response.getStatus() != Response.Status.OK.getStatusCode()) {
                        throw new WebApplicationException(Response.status(502).build());
                    }
                    JsonArray result = response.readEntity(JsonArray.class);
                    for (int index = 0; index < result.size(); index++) {
                        people.add(result.getJsonObject(index));
                    }
                    if (result.size() < PAGE_SIZE) {
                        return people;
                    }
                    page++;
                }
            }
        } finally {
            client.close();
        }
    }

    private SSLContext buildSslContext() {
        try {
            return SSLContext.getDefault();
        } catch (GeneralSecurityException e) {
            throw new ProcessingException("Could not load people service truststore", e);
        }
    }
}
