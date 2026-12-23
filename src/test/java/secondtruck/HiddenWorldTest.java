package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import secondtruck.HiddenWorld.Orders;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Shift.Worker;
import secondtruck.Surprises.GoesHome;
import secondtruck.Surprises.NewOrder;
import secondtruck.Surprises.SlowTime;

class HiddenWorldTest {

    /** If this fails on another Java version, the days are different there and the results cannot be compared. */
    @Test
    void seed1AlwaysGivesThisDay() {
        assertEquals("""
                Cold: 4 workers, Orders[firstTruck=48, secondTruckNow=28, secondTruckLater=12]
                Dry:  6 workers, Orders[firstTruck=54, secondTruckNow=49, secondTruckLater=22]
                Hidden speeds: [10, 9, 10, 9, 10, 8, 10, 10, 9, 10]
                New orders that really come: 14 cold, 13 dry""", new HiddenWorld(1).toString());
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

    @Test
    void allSurprisesStayInTheRangesOfThePlan() {
        int slowDays = 0;
        int stopDays = 0;
        int goHomeDays = 0;
        for (int seed = 1; seed <= 200; seed++) {
            Surprises surprises = new HiddenWorld(seed).surprises;
            for (NewOrder order : surprises.newOrders()) {
                assertBetween(1, 600, order.step());                    // until 15:00
            }
            for (SlowTime slow : surprises.slowTimes()) {
                int minutes = (slow.toStep() - slow.fromStep()) / 10;
                if (slow.speedPercent() == 0) {
                    stopDays++;
                    assertBetween(10, 20, minutes);
                    assertBetween(100, 1000, slow.fromStep());          // 14:10 to 15:40
                } else {
                    slowDays++;
                    assertBetween(40, 70, slow.speedPercent());
                    assertBetween(15, 60, minutes);
                    assertEquals(0, slow.fromStep());
                }
            }
            for (GoesHome goesHome : surprises.goHome()) {
                goHomeDays++;
                assertBetween(100, 1100, goesHome.step());              // 14:10 to 15:50
            }
        }
        // The plan says 50%, 15% and 10% of the days. Chance makes it a little more or less.
        assertBetween(80, 120, slowDays);
        assertBetween(15, 45, stopDays);
        assertBetween(8, 32, goHomeDays);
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
