package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static secondtruck.Shift.Area.COLD;
import static secondtruck.Shift.Area.DRY;
import static secondtruck.Shift.Truck.FIRST;

import org.junit.jupiter.api.Test;
import secondtruck.Shift.Area;

class BaselinePolicyTest {

    private final BaselinePolicy policy = new BaselinePolicy();

    @Test
    void itSends1ToColdAt14InTheWorkedExample() {
        Situation at14 = situation(2, 28, 3, 20, null);

        assertEquals(8, policy.expectedLate(at14, new Move(0, COLD)));
        assertEquals(0, policy.expectedLate(at14, new Move(1, COLD)));
        assertEquals(10, policy.expectedLate(at14, new Move(2, COLD)));
        assertEquals(new Move(1, COLD), policy.choose(at14));
    }

    @Test
    void itSends2ToDryAt15InTheWorkedExample() {
        Situation at15 = situation(3, 10, 2, 30, null);

        assertEquals(10, policy.expectedLate(at15, new Move(0, COLD)));
        assertEquals(2, policy.expectedLate(at15, new Move(1, DRY)));
        assertEquals(0, policy.expectedLate(at15, new Move(2, DRY)));
        assertEquals(new Move(2, DRY), policy.choose(at15));
    }

    @Test
    void ifAllChoicesAreEquallyGoodNobodyMoves() {
        assertEquals(new Move(0, COLD), policy.choose(situation(5, 10, 5, 10, null)));
    }

    @Test
    void ifTwoMovesAreEquallyGoodItMovesFewerWorkers() {
        Situation slowCold = situation(4, 43, 6, 46, COLD);

        assertEquals(15, policy.expectedLate(slowCold, new Move(0, COLD)));
        assertEquals(9, policy.expectedLate(slowCold, new Move(1, COLD)));
        assertEquals(9, policy.expectedLate(slowCold, new Move(2, COLD)));
        assertEquals(new Move(1, COLD), policy.choose(slowCold));
    }

    @Test
    void ifNoChoiceSavesAllOrdersItTakesTheOneWithTheFewestLate() {
        Situation tooManyOrders = situation(5, 100, 5, 30, null);

        assertEquals(34, policy.expectedLate(tooManyOrders, new Move(2, COLD)));
        assertEquals(new Move(2, COLD), policy.choose(tooManyOrders));
    }

    @Test
    void itKnowsThatASlowAreaPreparesLess() {
        // 30 slow minutes count as 15, and 30 are normal: 45 minutes, or 7 whole orders. 4 workers prepare 28.
        assertEquals(12, policy.expectedLate(situation(4, 40, 6, 0, COLD), new Move(0, COLD)));
        // A new worker comes after 12 minutes: 18 slow ones count as 9, and 30 are normal: 39 minutes, or 6 orders.
        assertEquals(6, policy.expectedLate(situation(4, 40, 6, 0, COLD), new Move(1, COLD)));
    }

    @Test
    void itKnowsThatABusyWorkerFinishesTheOrderBeforeWalking() {
        // All 4 cold workers have an order in their hands. A mover finishes it, walks, and prepares 7 in dry, not 8.
        Situation busyCold = new Situation(4, 4, 20, 6, 0, 68, null);

        assertEquals(1, policy.expectedLate(busyCold, new Move(1, DRY)));
        assertEquals(0, policy.expectedLate(busyCold, new Move(2, DRY)));
        assertEquals(new Move(2, DRY), policy.choose(busyCold));
    }

    @Test
    void itNeverLeavesAnAreaEmpty() {
        Situation oneWorkerInDry = situation(4, 100, 1, 0, null);

        assertFalse(oneWorkerInDry.allows(new Move(1, COLD)));
        assertTrue(oneWorkerInDry.allows(new Move(0, COLD)));
        assertEquals(new Move(0, COLD), policy.choose(oneWorkerInDry));
    }

    @Test
    void theSituationCountsAlsoTheOrdersInTheHandsOfWorkers() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 2, 10);
        shift.addOrders(FIRST, COLD, 5);
        new ShiftSimulator(shift, Disruptions.NONE).simulateOneStep();      // 2 orders are started, 3 wait

        assertEquals(new Situation(2, 2, 5, 0, 0, 0, null), Situation.of(shift, FIRST, null));
    }

    /** A situation where nobody has an order in their hands. */
    private static Situation situation(int coldWorkers, int coldOrders, int dryWorkers, int dryOrders, Area slowArea) {
        return new Situation(coldWorkers, 0, coldOrders, dryWorkers, 0, dryOrders, slowArea);
    }
}
