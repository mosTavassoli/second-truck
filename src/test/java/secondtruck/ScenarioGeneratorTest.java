package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import secondtruck.ScenarioGenerator.Orders;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Shift.Worker;
import secondtruck.Disruptions.WorkerDeparture;
import secondtruck.Disruptions.OrderArrival;
import secondtruck.Disruptions.Slowdown;

class ScenarioGeneratorTest {

    /** If this fails on another Java version, the days are different there and the results cannot be compared. */
    @Test
    void seed1AlwaysGivesThisDay() {
        assertEquals("""
                Cold: 4 workers, Orders[firstTruck=33, secondTruckNow=15, secondTruckLater=7]
                Dry:  6 workers, Orders[firstTruck=48, secondTruckNow=40, secondTruckLater=18]
                Hidden speeds: [10, 9, 10, 9, 10, 8, 10, 10, 9, 10]
                New orders that really come: 8 cold, 23 dry""", new ScenarioGenerator(1).toString());
    }

    @Test
    void anotherSeedGivesAnotherDay() {
        assertNotEquals(new ScenarioGenerator(1).toString(), new ScenarioGenerator(2).toString());
    }

    @Test
    void allNumbersStayInTheRangesOfThePlan() {
        for (int seed = 1; seed <= 200; seed++) {
            ScenarioGenerator scenario = new ScenarioGenerator(seed);
            assertBetween(3, 7, scenario.workersInCold);
            for (Worker worker : scenario.createShift().workers) {
                assertBetween(8, 12, worker.speed);
            }
            // 10 workers prepare 100 orders an hour, and a day has 80 to 95 for each truck.
            assertBetween(80, 95, scenario.cold.firstTruck() + scenario.dry.firstTruck());
            assertBetween(80, 95, secondTruck(scenario.cold) + secondTruck(scenario.dry));
            // Each area gets its fair part, and then up to 20 orders more or less.
            int fairPart = 95 * scenario.workersInCold / 10;
            assertBetween(80 * scenario.workersInCold / 10 - 20, fairPart + 20, scenario.cold.firstTruck());
            assertBetween(80 * scenario.workersInCold / 10 - 20, fairPart + 20, secondTruck(scenario.cold));
        }
    }

    @Test
    void theShiftHasTheWorkersAndOrdersOfTheDay() {
        Shift shift = new ScenarioGenerator(1).createShift();         // the day in the first test

        assertEquals(4, shift.workers.stream().filter(worker -> worker.area == Area.COLD).count());
        assertEquals(6, shift.workers.stream().filter(worker -> worker.area == Area.DRY).count());
        assertEquals(33, takeAllOrders(shift, Truck.FIRST, Area.COLD));
        assertEquals(48, takeAllOrders(shift, Truck.FIRST, Area.DRY));
        assertEquals(15, takeAllOrders(shift, Truck.SECOND, Area.COLD));
        assertEquals(40, takeAllOrders(shift, Truck.SECOND, Area.DRY));
    }

    @Test
    void allDisruptionsStayInTheRangesOfThePlan() {
        int slowDays = 0;
        int stopDays = 0;
        int goHomeDays = 0;
        for (int seed = 1; seed <= 200; seed++) {
            Disruptions disruptions = new ScenarioGenerator(seed).disruptions;
            for (OrderArrival order : disruptions.orderArrivals()) {
                assertBetween(1, 600, order.step());                    // until 15:00
            }
            for (Slowdown slow : disruptions.slowdowns()) {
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
            for (WorkerDeparture departure : disruptions.workerDepartures()) {
                goHomeDays++;
                assertBetween(100, 1100, departure.step());              // 14:10 to 15:50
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

    private static int secondTruck(Orders orders) {
        return orders.secondTruckNow() + orders.secondTruckLater();
    }

    private static void assertBetween(int min, int max, int number) {
        assertTrue(min <= number && number <= max, number + " is not between " + min + " and " + max);
    }
}
