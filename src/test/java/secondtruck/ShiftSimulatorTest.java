package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static secondtruck.Shift.Area.COLD;
import static secondtruck.Shift.Area.DRY;
import static secondtruck.Shift.Truck.FIRST;

import org.junit.jupiter.api.Test;

/** Small rules that the worked example does not show. */
class ShiftSimulatorTest {

    @Test
    void anOrderFinishedExactlyAt15IsNotLate() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 1, 10);
        shift.addOrders(FIRST, COLD, 10);       // 10 orders of 6 minutes: the last one is ready at 15:00

        new ShiftSimulator(shift, Disruptions.NONE).simulateOneHour();
        shift.leave(FIRST);

        assertEquals(0, shift.lateOrders);
    }

    @Test
    void aWalkingWorkerDoesNotCountAsAWorkerInTheArea() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 1, 10);
        shift.addWorkers(DRY, 2, 10);
        ShiftSimulator simulator = new ShiftSimulator(shift, Disruptions.NONE);

        simulator.move(1, COLD);
        simulator.simulateOneStep();                   // now this worker is walking to cold

        assertThrows(IllegalArgumentException.class, () -> simulator.move(1, DRY));
    }
}
