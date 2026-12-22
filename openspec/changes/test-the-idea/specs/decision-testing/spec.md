## ADDED Requirements

### Requirement: Try every choice on a copy
The tester SHALL play each allowed choice on copies of the shift and SHALL NOT change the shift itself.

#### Scenario: The shift stays the same
- **GIVEN** a shift at 14:00
- **WHEN** the tester has tried all allowed choices
- **THEN** the shift is exactly as it was before

### Requirement: Pick the choice with the fewest late orders
The tester SHALL pick the choice with the lowest average number of late orders over both trucks.

#### Scenario: Two choices are equal
- **GIVEN** two choices with the same average
- **WHEN** the tester picks one
- **THEN** it picks the one that moves fewer workers

### Requirement: Make a prediction that can be wrong
At 14:00 and at 15:00, the tester SHALL save a range of expected late orders for the choice it picks, before the shift
continues. The range covers all orders that can still be late.

#### Scenario: The result is compared later
- **GIVEN** the tester predicted 5 to 12 late orders
- **WHEN** the shift ends with 14 late orders
- **THEN** the program records that the prediction was wrong

### Requirement: Compare the players fairly
The program SHALL let all three players play the same shifts with the same information.

#### Scenario: One exam shift
- **WHEN** seed 10001 is played
- **THEN** do nothing, the simple rule, and the tested choice all start from the same shift
