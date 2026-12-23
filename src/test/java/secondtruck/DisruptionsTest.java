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
import secondtruck.Disruptions.WorkerDeparture;
import secondtruck.Disruptions.OrderArrival;
import secondtruck.Disruptions.Slowdown;

/** One small shift for each disruption. Every worker prepares 10 orders an hour, so one order takes 6 minutes. */
class DisruptionsTest {

    @Test
    void aSlowAreaPreparesFewerOrders() {
        // 24 minutes at half speed: 2 orders. Then 36 normal minutes: 6 orders. So 8 of 10 are ready.
        Slowdown slow = new Slowdown(COLD, 50, minute(0), minute(24));

        assertEquals(2, lateAt15(1, 10, new Disruptions(List.of(), List.of(slow), List.of())));
    }

    @Test
    void anAreaThatStopsPreparesNothing() {
        // It stops for 12 minutes. The other 48 minutes are enough for 8 of 10 orders.
        Slowdown stop = new Slowdown(COLD, 0, minute(30), minute(42));

        assertEquals(2, lateAt15(1, 10, new Disruptions(List.of(), List.of(stop), List.of())));
    }

    @Test
    void nobodyStartsAnOrderInAnAreaThatStopped() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 1, 10);
        shift.addOrders(FIRST, COLD, 1);
        Slowdown stop = new Slowdown(COLD, 0, minute(0), minute(10));
        new ShiftSimulator(shift, new Disruptions(List.of(), List.of(stop), List.of())).simulateOneStep();

        assertTrue(shift.takeOrder(FIRST, COLD));       // the order still waits
    }

    @Test
    void aStopIsStrongerThanASlowTime() {
        Slowdown slow = new Slowdown(COLD, 50, minute(0), minute(60));
        Slowdown stop = new Slowdown(COLD, 0, minute(30), minute(42));
        Disruptions disruptions = new Disruptions(List.of(), List.of(slow, stop), List.of());

        assertEquals(50, disruptions.speedPercent(COLD, minute(30) - 1));
        assertEquals(0, disruptions.speedPercent(COLD, minute(30)));
        assertEquals(0, disruptions.speedPercent(COLD, minute(42) - 1));
        assertEquals(50, disruptions.speedPercent(COLD, minute(42)));
    }

    @Test
    void theOtherAreaIsNotSlow() {
        Slowdown slowDry = new Slowdown(DRY, 50, minute(0), minute(60));

        assertEquals(0, lateAt15(1, 10, new Disruptions(List.of(), List.of(slowDry), List.of())));
    }

    @Test
    void theOrderOfAWorkerWhoGoesHomeIsNotLost() {
        // Worker 0 finishes 5 orders and goes home in the middle of the next one. Worker 1 finishes 10. So 15 of 16.
        WorkerDeparture departure = new WorkerDeparture(0, minute(33));

        assertEquals(1, lateAt15(2, 16, new Disruptions(List.of(), List.of(), List.of(departure))));
    }

    @Test
    void aNewOrderComesAtItsTime() {
        Shift shift = new Shift();
        OrderArrival order = new OrderArrival(COLD, 2);
        ShiftSimulator simulator = new ShiftSimulator(shift, new Disruptions(List.of(order), List.of(), List.of()));

        simulator.simulateOneStep();
        assertFalse(shift.takeOrder(SECOND, COLD));
        simulator.simulateOneStep();
        assertTrue(shift.takeOrder(SECOND, COLD));
    }

    @Test
    void aWorkerWhoGoesHomeAt15CannotMoveAt15() {
        Shift shift = new Shift();
        shift.addWorkers(DRY, 2, 10);
        WorkerDeparture departure = new WorkerDeparture(0, minute(60));
        ShiftSimulator simulator = new ShiftSimulator(shift, new Disruptions(List.of(), List.of(), List.of(departure)));
        simulator.simulateOneHour();

        assertThrows(IllegalArgumentException.class, () -> simulator.move(1, COLD));       // only 1 worker is left
    }

    @Test
    void doNothingIsAlwaysAllowed() {
        Shift shift = new Shift();                                                      // nobody is there
        new ShiftSimulator(shift, Disruptions.NONE).move(0, COLD);
    }

    /** Simulates from 14:00 to 15:00 with workers and orders only in cold. */
    private static int lateAt15(int workers, int orders, Disruptions disruptions) {
        Shift shift = new Shift();
        shift.addWorkers(COLD, workers, 10);
        shift.addOrders(FIRST, COLD, orders);
        new ShiftSimulator(shift, disruptions).simulateOneHour();
        shift.leave(FIRST);
        return shift.lateOrders;
    }

    private static int minute(int minute) {
        return minute * ShiftSimulator.STEPS_IN_ONE_MINUTE;
    }
}
