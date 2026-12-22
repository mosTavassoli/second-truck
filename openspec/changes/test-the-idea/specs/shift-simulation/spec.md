## ADDED Requirements

### Requirement: Play a shift
The program SHALL play a shift with two areas and two trucks and count the orders that miss their truck.

#### Scenario: The hand example, nobody moves
- **GIVEN** cold has 2 workers, 28 orders for 15:00, and 10 for 16:00
- **AND** dry has 3 workers, 20 orders for 15:00, and 30 for 16:00
- **AND** every worker prepares exactly 10 orders an hour
- **WHEN** nobody moves
- **THEN** 8 orders are late

#### Scenario: The hand example, one worker moves and stays
- **GIVEN** the same shift
- **WHEN** 1 worker moves from dry to cold at 14:00
- **THEN** 0 orders are late at 15:00 and 10 at 16:00

#### Scenario: The hand example, one worker helps and goes back
- **GIVEN** the same shift
- **WHEN** 1 worker moves to cold at 14:00 and back to dry at 15:00
- **THEN** 0 orders are late at 15:00 and 2 at 16:00

#### Scenario: The hand example, one worker helps and two go back
- **GIVEN** the same shift
- **WHEN** 1 worker moves to cold at 14:00 and 2 workers move to dry at 15:00
- **THEN** no order is late

### Requirement: Finish exactly on time
An order that is finished exactly when the truck leaves SHALL count as in time.

#### Scenario: Finished at 15:00
- **GIVEN** an order for the 15:00 truck
- **WHEN** a worker finishes it at exactly 15:00
- **THEN** the order is not late

### Requirement: Each area keeps a worker
The program SHALL refuse a move that leaves an area with no worker.

#### Scenario: Only two workers in dry
- **GIVEN** dry has 2 workers
- **WHEN** a player looks at the allowed choices
- **THEN** "move 2 workers to cold" is not one of them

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
