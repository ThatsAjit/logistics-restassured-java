package com.freight.api.bdd.steps;

import com.freight.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.Map;

public class PickupSteps {

    private final ScenarioContext ctx;

    public PickupSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I schedule a pickup with:")
    public void iScheduleAPickupWith(Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        fields.forEach((k, v) -> body.put(k, v.matches("\\d+") ? Integer.parseInt(v) : v));
        ctx.lastResponse(ctx.api().schedulePickup(body));
    }

    @When("I fetch pickup {string}")
    public void iFetchPickup(String pickupId) {
        ctx.lastResponse(ctx.api().pickup(pickupId));
    }

    @When("I cancel pickup {string}")
    public void iCancelPickup(String pickupId) {
        ctx.lastResponse(ctx.api().cancelPickup(pickupId));
    }
}
