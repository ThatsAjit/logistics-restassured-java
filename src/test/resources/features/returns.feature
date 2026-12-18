@returns
Feature: Returns
  A delivered shipment can be returned: the customer requests an RMA number and a label, drops the
  parcel off within two weeks and the warehouse receives it once.

  Scenario: Requesting a return for a delivered shipment issues an RMA with a label
    When I request a return for shipment "SHP-2000" with:
      | reason  | DAMAGED             |
      | comment | Box arrived crushed |
    Then the response status is 201
    And the response matches the schema "return.json"
    And the "rmaNumber" starts with "RMA-"
    And the response contains the fields:
      | trackingNumber | SHP-2000            |
      | reason         | DAMAGED             |
      | comment        | Box arrived crushed |
      | status         | REQUESTED           |
    And the return label is a PDF link
    And the parcel must be dropped off within 14 days

  Scenario: A return cannot be requested before the shipment is delivered
    When I request a return for shipment "SHP-1000" with:
      | reason | WRONG_ITEM |
    Then the response status is 409
    And the error code is "SHIPMENT_NOT_DELIVERED"

  Scenario: A return without a reason is rejected
    When I request a return for shipment "SHP-2000" with:
      | comment | no reason given |
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | reason |

  Scenario: A return is fetched by its RMA number
    When I fetch return "RMA-5000"
    Then the response status is 200
    And the response matches the schema "return.json"
    And the response contains the fields:
      | rmaNumber      | RMA-5000   |
      | trackingNumber | SHP-2000   |
      | reason         | WRONG_ITEM |
      | status         | REQUESTED  |

  Scenario: The warehouse receives a returned parcel only once
    When I receive return "RMA-5000" at the warehouse
    Then the response status is 200
    And the response contains the fields:
      | status | RECEIVED |
    And the response has the fields:
      | receivedAt |
    When I receive return "RMA-5000" at the warehouse
    Then the response status is 409
    And the error code is "RETURN_ALREADY_RECEIVED"
    When I fetch return "RMA-5000"
    Then the response contains the fields:
      | status | RECEIVED |

  Scenario: A return for an unknown shipment returns 404
    When I request a return for shipment "SHP-0000" with:
      | reason | DAMAGED |
    Then the response status is 404
    And the error code is "SHIPMENT_NOT_FOUND"

  Scenario: An unknown RMA number returns 404
    When I fetch return "RMA-0000"
    Then the response status is 404
    And the error code is "RETURN_NOT_FOUND"
    And the error message is "Return RMA-0000 not found"
