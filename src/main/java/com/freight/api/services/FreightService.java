package com.freight.api.services;

import com.freight.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Freight API: rate quotes, shipments, status transitions and tracking events. */
public class FreightService {

    private final ApiClient client;

    public FreightService(ApiClient client) {
        this.client = client;
    }

    public Response quoteRate(Double weightKg, String zone) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (weightKg != null) {
            body.put("weightKg", weightKg);
        }
        body.put("zone", zone);
        return given().spec(client.spec()).body(body).post("/api/rates");
    }

    public Response createShipment(Map<String, Object> shipment) {
        return given().spec(client.spec()).body(shipment).post("/api/shipments");
    }

    public Response shipment(String trackingNumber) {
        return given().spec(client.spec()).get("/api/shipments/{tracking}", trackingNumber);
    }

    public Response updateStatus(String trackingNumber, String status) {
        return given().spec(client.spec())
                .body(Map.of("status", status))
                .put("/api/shipments/{tracking}/status", trackingNumber);
    }

    public Response schedulePickup(Map<String, Object> pickup) {
        return given().spec(client.spec()).body(pickup).post("/api/pickups");
    }

    public Response pickup(String pickupId) {
        return given().spec(client.spec()).get("/api/pickups/{id}", pickupId);
    }

    public Response cancelPickup(String pickupId) {
        return given().spec(client.spec()).delete("/api/pickups/{id}", pickupId);
    }

    /** POST /api/shipments/{tracking}/returns with a reason and an optional comment. */
    public Response requestReturn(String trackingNumber, Map<String, Object> request) {
        return given().spec(client.spec()).body(request).post("/api/shipments/{tracking}/returns", trackingNumber);
    }

    public Response returnByRma(String rmaNumber) {
        return given().spec(client.spec()).get("/api/returns/{rma}", rmaNumber);
    }

    public Response receiveReturn(String rmaNumber) {
        return given().spec(client.spec()).post("/api/returns/{rma}/receive", rmaNumber);
    }

    public Response events(String trackingNumber) {
        return given().spec(client.spec()).get("/api/shipments/{tracking}/events", trackingNumber);
    }
}
