package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import secondtruck.HiddenWorld.Orders;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Shift.Worker;

class HiddenWorldTest {

    /** If this fails on another Java version, the days are different there and the results cannot be compared. */
    @Test
    void seed1AlwaysGivesThisDay() {
        assertEquals("""
                Cold: 4 workers, Orders[firstTruck=48, secondTruckNow=28, secondTruckLater=12]
                Dry:  6 workers, Orders[firstTruck=54, secondTruckNow=49, secondTruckLater=22]
                Hidden speeds: [10, 9, 10, 9, 10, 8, 10, 10, 9, 10]""", new HiddenWorld(1).toString());
    }

    @Test
    void anotherSeedGivesAnotherDay() {
        assertNotEquals(new HiddenWorld(1).toString(), new HiddenWorld(2).toString());
    }

    @Test
    void allNumbersStayInTheRangesOfThePlan() {
        for (int seed = 1; seed <= 200; seed++) {
            HiddenWorld world = new HiddenWorld(seed);
            assertBetween(3, 7, world.workersInCold);
            for (Worker worker : world.createShift().workers) {
                assertBetween(8, 12, worker.speed);
            }
            checkOrders(world.cold, world.workersInCold);
            checkOrders(world.dry, HiddenWorld.WORKERS - world.workersInCold);
        }
    }

    @Test
    void theShiftHasTheWorkersAndOrdersOfTheDay() {
        Shift shift = new HiddenWorld(1).createShift();         // the day in the first test

        assertEquals(4, shift.workers.stream().filter(worker -> worker.area == Area.COLD).count());
        assertEquals(6, shift.workers.stream().filter(worker -> worker.area == Area.DRY).count());
        assertEquals(48, takeAllOrders(shift, Truck.FIRST, Area.COLD));
        assertEquals(54, takeAllOrders(shift, Truck.FIRST, Area.DRY));
        assertEquals(28, takeAllOrders(shift, Truck.SECOND, Area.COLD));
        assertEquals(49, takeAllOrders(shift, Truck.SECOND, Area.DRY));
    }

    private static int takeAllOrders(Shift shift, Truck truck, Area area) {
        int count = 0;
        while (shift.takeOrder(truck, area)) {
            count++;
        }
        return count;
    }

    private static void checkOrders(Orders orders, int workers) {
        assertBetween(7 * workers, 12 * workers, orders.firstTruck());
        assertBetween(7 * workers, 12 * workers, orders.secondTruckNow() + orders.secondTruckLater());
    }

    private static void assertBetween(int min, int max, int number) {
        assertTrue(min <= number && number <= max, number + " is not between " + min + " and " + max);
    }
}
