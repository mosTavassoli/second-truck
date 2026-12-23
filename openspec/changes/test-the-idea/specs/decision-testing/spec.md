## ADDED Requirements

### Requirement: Try every choice on a copy
The simulation policy SHALL play each allowed choice on copies of the shift and SHALL NOT change the shift itself.

#### Scenario: The shift stays the same
- **GIVEN** a shift at 14:00
- **WHEN** the simulation policy has tried all allowed choices
- **THEN** the shift is exactly as it was before

### Requirement: Pick the choice with the fewest late orders
The simulation policy SHALL pick the choice with the lowest average number of late orders over both trucks.

#### Scenario: Two choices are equal
- **GIVEN** two choices with the same average
- **WHEN** the simulation policy picks one
- **THEN** it picks the one that moves fewer workers

### Requirement: Make a prediction that can be wrong
At 14:00 and at 15:00, the simulation policy SHALL save a range of expected late orders for the choice it picks, before the shift
continues. The range covers all orders that can still be late.

#### Scenario: The result is compared later
- **GIVEN** the simulation policy predicted 5 to 12 late orders
- **WHEN** the shift ends with 14 late orders
- **THEN** the program records that the prediction was wrong

### Requirement: A good simple rule as the baseline
The baseline policy SHALL pick the allowed choice with the fewest late orders for the next truck, in both areas together.

#### Scenario: The worked example
- **WHEN** the baseline policy decides at 14:00 and at 15:00 in the worked example
- **THEN** it sends 1 worker to cold, then 2 to dry, and no order is late

#### Scenario: Two choices are equally good
- **WHEN** two choices have the same number of late orders
- **THEN** it takes the one that moves fewer workers, and if that is also equal, the one to cold

### Requirement: Know the best possible result
The program SHALL find the fewest late orders that are possible on a day, by trying every pair of moves.

#### Scenario: A policy cannot beat it
- **WHEN** any policy decides on a day
- **THEN** its late orders are not fewer than the best possible result of that day

### Requirement: Compare the policies fairly
The program SHALL let all three policies handle the same shifts with the same information.

#### Scenario: One exam shift
- **WHEN** seed 10001 is played
- **THEN** do nothing, the baseline policy, and the simulation policy all start from the same shift
