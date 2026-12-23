package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExperimentTest {

    @Test
    void theSameDayGivesTheSameResult() {
        assertEquals(
                Experiment.lateOrders(new ScenarioGenerator(7), new BaselinePolicy()),
                Experiment.lateOrders(new ScenarioGenerator(7), new BaselinePolicy()));
    }

    @Test
    void doNothingAndTheBaselineAreNeverBetterThanTheBestPossible() {
        for (int seed = 1; seed <= 50; seed++) {
            ScenarioGenerator scenario = new ScenarioGenerator(seed);
            int best = Experiment.bestPossible(scenario);

            assertTrue(best <= Experiment.lateOrders(scenario, Experiment.DO_NOTHING));
            assertTrue(best <= Experiment.lateOrders(scenario, new BaselinePolicy()));
        }
    }

    @Test
    void aPolicyCannotUseAnotherMove() {
        Policy sendsThree = situation -> new Move(3, Shift.Area.COLD);

        assertThrows(IllegalArgumentException.class, () -> Experiment.lateOrders(new ScenarioGenerator(1), sendsThree));
    }

    /** If this fails, the days are too easy or hopeless, and then no exam can tell us which policy is better. */
    @Test
    void goodDecisionsCanSaveManyOrdersOnThePracticeDays() {
        int baseline = 0;
        int best = 0;
        for (int seed = 1; seed <= Experiment.PRACTICE_DAYS; seed++) {
            ScenarioGenerator scenario = new ScenarioGenerator(seed);
            baseline += Experiment.lateOrders(scenario, new BaselinePolicy());
            best += Experiment.bestPossible(scenario);
        }
        assertTrue(100 * (baseline - best) >= 15 * baseline, baseline + " late, and " + best + " is the best possible");
    }
}
