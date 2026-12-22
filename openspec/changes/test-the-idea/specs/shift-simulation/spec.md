## ADDED Requirements

### Requirement: Play a shift
The program SHALL play a shift with two areas and two trucks and count the orders that miss their truck.

#### Scenario: The hand example, nobody moves
- **GIVEN** cold has 2 workers, 28 orders for 15:00, and 10 for 16:00
- **AND** dry has 3 workers, 20 orders for 15:00, and 32 for 16:00
- **AND** every worker prepares exactly 10 orders an hour
- **WHEN** nobody moves
- **THEN** 8 orders are late

#### Scenario: The hand example, one worker moves and stays
- **GIVEN** the same shift
- **WHEN** 1 worker moves from dry to cold at 14:00
- **THEN** 0 orders are late at 15:00 and 12 at 16:00

#### Scenario: The hand example, one worker helps and goes back
- **GIVEN** the same shift
- **WHEN** 1 worker moves to cold at 14:00 and back to dry at 15:00
- **THEN** 0 orders are late at 15:00 and 4 at 16:00

### Requirement: Moving costs time
A worker who changes area SHALL prepare no orders for 12 minutes.

#### Scenario: One hour with a move
- **GIVEN** a worker who prepares 10 orders an hour
- **WHEN** the worker changes area at 14:00
- **THEN** the worker finishes 8 orders by 15:00

### Requirement: The same seed gives the same shift
The program SHALL create exactly the same shift, with the same surprises, every time it gets the same seed.

#### Scenario: Run it again
- **WHEN** seed 7 is played two times with the same choices
- **THEN** both runs give the same late orders

### Requirement: Surprises stay hidden
The program SHALL NOT give a player information about surprises that have not happened yet.

#### Scenario: A worker goes home early
- **GIVEN** a shift where a worker goes home at 14:40
- **WHEN** a player decides at 14:00
- **THEN** the player does not know about it
