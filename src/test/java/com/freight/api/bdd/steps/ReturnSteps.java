package com.freight.api.bdd.steps;

import com.freight.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Returns requested against delivered shipments and received at the warehouse. */
public class ReturnSteps {

    private final ScenarioContext ctx;

    public ReturnSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    /** Table keys: reason and an optional comment. */
    @When("I request a return for shipment {string} with:")
    public void iRequestAReturnForShipmentWith(String trackingNumber, Map<String, String> fields) {
        ctx.lastResponse(ctx.api().requestReturn(trackingNumber, new LinkedHashMap<>(fields)));
    }

    @When("I fetch return {string}")
    public void iFetchReturn(String rmaNumber) {
        ctx.lastResponse(ctx.api().returnByRma(rmaNumber));
    }

    @When("I receive return {string} at the warehouse")
    public void iReceiveReturnAtTheWarehouse(String rmaNumber) {
        ctx.lastResponse(ctx.api().receiveReturn(rmaNumber));
    }

    @Then("the return label is a PDF link")
    public void theReturnLabelIsAPdfLink() {
        String url = ctx.lastResponse().path("labelUrl");
        assertTrue(url != null && url.matches("https://.+\\.pdf"), "labelUrl: " + url);
    }

    @Then("the parcel must be dropped off within {int} days")
    public void theParcelMustBeDroppedOffWithinDays(int days) {
        Response r = ctx.lastResponse();
        LocalDate requested = LocalDate.parse(r.path("requestedOn"));
        LocalDate dropOffBy = LocalDate.parse(r.path("dropOffBy"));
        assertEquals(dropOffBy, requested.plusDays(days), "dropOffBy for requestedOn " + requested);
    }
}
