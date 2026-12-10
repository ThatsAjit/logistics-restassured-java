@pickups
Feature: Pickup bookings
  A pickup is booked for a date and time window; it can be cancelled until the driver has collected it.

  Scenario: Scheduling a pickup returns a pickup id and a SCHEDULED status
    When I schedule a pickup with:
      | address | 12 Dock Road, Kolkata |
      | date    | 2026-12-15            |
      | window  | 09:00-12:00           |
      | parcels | 3                     |
    Then the response status is 201
    And the response matches the schema "pickup.json"
    And the "pickupId" starts with "PCK-"
    And the response contains the fields:
      | status  | SCHEDULED   |
      | window  | 09:00-12:00 |
      | parcels | 3           |

  Scenario: A pickup in the past is rejected
    When I schedule a pickup with:
      | address | 12 Dock Road, Kolkata |
      | date    | 2025-01-10            |
      | window  | 09:00-12:00           |
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | date |

  Scenario: A scheduled pickup can be cancelled
    When I fetch pickup "PCK-500"
    Then the response status is 200
    And the response contains the fields:
      | status | SCHEDULED |
    When I cancel pickup "PCK-500"
    Then the response status is 200
    And the response contains the fields:
      | status | CANCELLED |
    When I fetch pickup "PCK-500"
    Then the response contains the fields:
      | status | CANCELLED |

  Scenario: A collected pickup cannot be cancelled
    When I cancel pickup "PCK-501"
    Then the response status is 409
    And the error code is "PICKUP_ALREADY_COLLECTED"

  Scenario: An unknown pickup returns 404
    When I fetch pickup "PCK-0000"
    Then the response status is 404
    And the error code is "PICKUP_NOT_FOUND"
