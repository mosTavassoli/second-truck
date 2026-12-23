package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static secondtruck.Shift.Area.COLD;
import static secondtruck.Shift.Area.DRY;
import static secondtruck.Shift.Truck.FIRST;

import org.junit.jupiter.api.Test;

/** Small rules that the hand example does not show. */
class ShiftPlayerTest {

    @Test
    void anOrderFinishedExactlyAt15IsNotLate() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 1, 10);
        shift.addOrders(FIRST, COLD, 10);       // 10 orders of 6 minutes: the last one is ready at 15:00

        new ShiftPlayer(shift, Surprises.NONE).playOneHour();
        shift.leave(FIRST);

        assertEquals(0, shift.lateOrders);
    }

    @Test
    void aWalkingWorkerDoesNotCountAsAWorkerInTheArea() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 1, 10);
        shift.addWorkers(DRY, 2, 10);
        ShiftPlayer player = new ShiftPlayer(shift, Surprises.NONE);

        player.move(1, COLD);
        player.playOneStep();                   // now this worker is walking to cold

        assertThrows(IllegalArgumentException.class, () -> player.move(1, DRY));
    }
}
