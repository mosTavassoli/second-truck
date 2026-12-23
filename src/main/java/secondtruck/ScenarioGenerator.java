package secondtruck;

import static secondtruck.ShiftSimulator.STEPS_IN_ONE_HOUR;
import static secondtruck.ShiftSimulator.STEPS_IN_ONE_MINUTE;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Disruptions.WorkerDeparture;
import secondtruck.Disruptions.OrderArrival;
import secondtruck.Disruptions.Slowdown;

/** Creates one day from a seed. The same seed always gives the same day. A policy cannot see everything in here. */
class ScenarioGenerator {

    static final int WORKERS = 10;

    /** The orders of one area. Some orders for the second truck are not there yet at 14:00. */
    record Orders(int firstTruck, int secondTruckNow, int secondTruckLater) { }

    final int workersInCold;
    private final int[] speeds = new int[WORKERS];      // hidden: a policy only knows "about 10 an hour"
    final Orders cold;
    final Orders dry;
    final Disruptions disruptions;                          // hidden

    ScenarioGenerator(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        workersInCold = pick(random, 3, 7);
        for (int i = 0; i < WORKERS; i++) {
            speeds[i] = pick(random, 8, 12);
        }
        int[] firstTruck = createOrders(random);
        int[] secondTruck = createOrders(random);
        cold = planOrders(firstTruck[0], secondTruck[0]);
        dry = planOrders(firstTruck[1], secondTruck[1]);
        disruptions = createDisruptions(random);
    }

    /**
     * The orders of one truck: first cold, then dry. Together they are 80% to 95% of what all workers can do in an hour.
     * But up to 20 of them, the work of 2 workers, are in the wrong area. So a good move can help.
     */
    private int[] createOrders(SplittableRandom random) {
        int allOrders = pick(random, 80, 95);           // all workers can do 100
        int extraInCold = pick(random, -20, 20);        // less than 0: dry has too many
        int coldOrders = allOrders * workersInCold / WORKERS + extraInCold;
        return new int[] {coldOrders, allOrders - coldOrders};
    }

    /** 70% of the orders for the second truck are there at 14:00, rounded down. */
    private static Orders planOrders(int firstTruck, int secondTruck) {
        int now = secondTruck * 70 / 100;
        return new Orders(firstTruck, now, secondTruck - now);
    }

    private Disruptions createDisruptions(SplittableRandom random) {
        List<OrderArrival> orderArrivals = new ArrayList<>();
        addOrderArrivals(orderArrivals, random, Area.COLD, cold.secondTruckLater);
        addOrderArrivals(orderArrivals, random, Area.DRY, dry.secondTruckLater);

        List<Slowdown> slowdowns = new ArrayList<>();
        if (happens(random, 50)) {              // an area is slow from 14:00
            slowdowns.add(new Slowdown(pickArea(random), pick(random, 40, 70), 0, pickMinute(random, 15, 60)));
        }
        if (happens(random, 15)) {              // an area stops, between 14:10 and 16:00
            int from = pickMinute(random, 10, 100);
            slowdowns.add(new Slowdown(pickArea(random), 0, from, from + pickMinute(random, 10, 20)));
        }

        List<WorkerDeparture> workerDepartures = new ArrayList<>();
        if (happens(random, 10)) {              // a worker goes home, between 14:10 and 15:50
            workerDepartures.add(new WorkerDeparture(pick(random, 0, WORKERS - 1), pickMinute(random, 10, 110)));
        }
        return new Disruptions(List.copyOf(orderArrivals), List.copyOf(slowdowns), List.copyOf(workerDepartures));
    }

    /** 50% to 150% of the planned orders really come, each at its own time between 14:00 and 15:00. */
    private static void addOrderArrivals(List<OrderArrival> orderArrivals, SplittableRandom random, Area area, int planned) {
        long count = Math.round(planned * pick(random, 50, 150) / 100.0);
        for (int i = 0; i < count; i++) {
            orderArrivals.add(new OrderArrival(area, pick(random, 1, STEPS_IN_ONE_HOUR)));
        }
    }

    /** Picks a whole number from min to max. Every number has the same chance. */
    private static int pick(SplittableRandom random, int min, int max) {
        return random.nextInt(min, max + 1);
    }

    /** Picks a whole minute, and returns it in steps. */
    private static int pickMinute(SplittableRandom random, int min, int max) {
        return pick(random, min, max) * STEPS_IN_ONE_MINUTE;
    }

    private static Area pickArea(SplittableRandom random) {
        return Area.values()[pick(random, 0, 1)];
    }

    /** True in this many of 100 days. */
    private static boolean happens(SplittableRandom random, int percent) {
        return pick(random, 1, 100) <= percent;
    }

    /** Creates a fresh shift at 14:00. We call it once for each simulator, so they all start with the same day. */
    Shift createShift() {
        Shift shift = new Shift();
        for (int i = 0; i < WORKERS; i++) {
            shift.addWorkers(i < workersInCold ? Area.COLD : Area.DRY, 1, speeds[i]);
        }
        addOrders(shift, Area.COLD, cold);
        addOrders(shift, Area.DRY, dry);
        return shift;
    }

    private static void addOrders(Shift shift, Area area, Orders orders) {
        shift.addOrders(Truck.FIRST, area, orders.firstTruck);
        shift.addOrders(Truck.SECOND, area, orders.secondTruckNow);
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("Cold: " + workersInCold + " workers, " + cold + "\n"
                + "Dry:  " + (WORKERS - workersInCold) + " workers, " + dry + "\n"
                + "Hidden speeds: " + Arrays.toString(speeds) + "\n"
                + "New orders that really come: " + countOrderArrivals(Area.COLD) + " cold, " + countOrderArrivals(Area.DRY) + " dry");
        for (Slowdown slow : disruptions.slowdowns()) {
            text.append("\n" + slow.area() + " works at " + slow.speedPercent() + "% from " + clock(slow.fromStep())
                    + " to " + clock(slow.toStep()));
        }
        for (WorkerDeparture departure : disruptions.workerDepartures()) {
            text.append("\nWorker " + departure.workerNumber() + " goes home at " + clock(departure.step()));
        }
        return text.toString();
    }

    private long countOrderArrivals(Area area) {
        return disruptions.orderArrivals().stream().filter(order -> order.area() == area).count();
    }

    /** Step 0 is 14:00, and step 300 is 14:30. */
    private static String clock(int step) {
        return "%d:%02d".formatted(14 + step / STEPS_IN_ONE_HOUR, step % STEPS_IN_ONE_HOUR / STEPS_IN_ONE_MINUTE);
    }

    /** Shows one day. Give a seed, or see the day of seed 2. */
    public static void main(String[] args) {
        long seed = args.length == 0 ? 2 : Long.parseLong(args[0]);
        ScenarioGenerator scenario = new ScenarioGenerator(seed);
        System.out.println("Seed " + seed + "\n" + scenario);

        System.out.println("If nobody moves: " + Experiment.lateOrders(scenario, Experiment.DO_NOTHING) + " late");
        System.out.println("With the baseline policy: " + Experiment.lateOrders(scenario, new BaselinePolicy()) + " late");
        System.out.println("Best possible: " + Experiment.bestPossible(scenario) + " late");
    }
}
