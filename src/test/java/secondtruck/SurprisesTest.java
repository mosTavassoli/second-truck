package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static secondtruck.Shift.Area.COLD;
import static secondtruck.Shift.Area.DRY;
import static secondtruck.Shift.Truck.FIRST;
import static secondtruck.Shift.Truck.SECOND;

import java.util.List;
import org.junit.jupiter.api.Test;
import secondtruck.Surprises.GoesHome;
import secondtruck.Surprises.NewOrder;
import secondtruck.Surprises.SlowTime;

/** One small shift for each surprise. Every worker prepares 10 orders an hour, so one order takes 6 minutes. */
class SurprisesTest {

    @Test
    void aSlowAreaPreparesFewerOrders() {
        // 24 minutes at half speed: 2 orders. Then 36 normal minutes: 6 orders. So 8 of 10 are ready.
        SlowTime slow = new SlowTime(COLD, 50, minute(0), minute(24));

        assertEquals(2, lateAt15(1, 10, new Surprises(List.of(), List.of(slow), List.of())));
    }

    @Test
    void anAreaThatStopsPreparesNothing() {
        // It stops for 12 minutes. The other 48 minutes are enough for 8 of 10 orders.
        SlowTime stop = new SlowTime(COLD, 0, minute(30), minute(42));

        assertEquals(2, lateAt15(1, 10, new Surprises(List.of(), List.of(stop), List.of())));
    }

    @Test
    void nobodyStartsAnOrderInAnAreaThatStopped() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 1, 10);
        shift.addOrders(FIRST, COLD, 1);
        SlowTime stop = new SlowTime(COLD, 0, minute(0), minute(10));
        new ShiftPlayer(shift, new Surprises(List.of(), List.of(stop), List.of())).playOneStep();

        assertTrue(shift.takeOrder(FIRST, COLD));       // the order still waits
    }

    @Test
    void aStopIsStrongerThanASlowTime() {
        SlowTime slow = new SlowTime(COLD, 50, minute(0), minute(60));
        SlowTime stop = new SlowTime(COLD, 0, minute(30), minute(42));
        Surprises surprises = new Surprises(List.of(), List.of(slow, stop), List.of());

        assertEquals(50, surprises.speedPercent(COLD, minute(30) - 1));
        assertEquals(0, surprises.speedPercent(COLD, minute(30)));
        assertEquals(0, surprises.speedPercent(COLD, minute(42) - 1));
        assertEquals(50, surprises.speedPercent(COLD, minute(42)));
    }

    @Test
    void theOtherAreaIsNotSlow() {
        SlowTime slowDry = new SlowTime(DRY, 50, minute(0), minute(60));

        assertEquals(0, lateAt15(1, 10, new Surprises(List.of(), List.of(slowDry), List.of())));
    }

    @Test
    void theOrderOfAWorkerWhoGoesHomeIsNotLost() {
        // Worker 0 finishes 5 orders and goes home in the middle of the next one. Worker 1 finishes 10. So 15 of 16.
        GoesHome goesHome = new GoesHome(0, minute(33));

        assertEquals(1, lateAt15(2, 16, new Surprises(List.of(), List.of(), List.of(goesHome))));
    }

    @Test
    void aNewOrderComesAtItsTime() {
        Shift shift = new Shift();
        NewOrder order = new NewOrder(COLD, 2);
        ShiftPlayer player = new ShiftPlayer(shift, new Surprises(List.of(order), List.of(), List.of()));

        player.playOneStep();
        assertFalse(shift.takeOrder(SECOND, COLD));
        player.playOneStep();
        assertTrue(shift.takeOrder(SECOND, COLD));
    }

    @Test
    void aWorkerWhoGoesHomeAt15CannotMoveAt15() {
        Shift shift = new Shift();
        shift.addWorkers(DRY, 2, 10);
        GoesHome goesHome = new GoesHome(0, minute(60));
        ShiftPlayer player = new ShiftPlayer(shift, new Surprises(List.of(), List.of(), List.of(goesHome)));
        player.playOneHour();

        assertThrows(IllegalArgumentException.class, () -> player.move(1, COLD));       // only 1 worker is left
    }

    @Test
    void doNothingIsAlwaysAllowed() {
        Shift shift = new Shift();                                                      // nobody is there
        new ShiftPlayer(shift, Surprises.NONE).move(0, COLD);
    }

    /** Plays from 14:00 to 15:00 with workers and orders only in cold. */
    private static int lateAt15(int workers, int orders, Surprises surprises) {
        Shift shift = new Shift();
        shift.addWorkers(COLD, workers, 10);
        shift.addOrders(FIRST, COLD, orders);
        new ShiftPlayer(shift, surprises).playOneHour();
        shift.leave(FIRST);
        return shift.lateOrders;
    }

    private static int minute(int minute) {
        return minute * ShiftPlayer.STEPS_IN_ONE_MINUTE;
    }
}
