package secondtruck;

import static secondtruck.ShiftPlayer.STEPS_IN_ONE_HOUR;
import static secondtruck.ShiftPlayer.STEPS_IN_ONE_MINUTE;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Surprises.GoesHome;
import secondtruck.Surprises.NewOrder;
import secondtruck.Surprises.SlowTime;

/** Creates one day from a seed. The same seed always gives the same day. The players cannot see everything in here. */
class HiddenWorld {

    static final int WORKERS = 10;

    /** The orders of one area. Some orders for the second truck are not there yet at 14:00. */
    record Orders(int firstTruck, int secondTruckNow, int secondTruckLater) { }

    final int workersInCold;
    private final int[] speeds = new int[WORKERS];      // hidden: the players only know "about 10 an hour"
    final Orders cold;
    final Orders dry;
    final Surprises surprises;                          // hidden

    HiddenWorld(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        workersInCold = pick(random, 3, 7);
        for (int i = 0; i < WORKERS; i++) {
            speeds[i] = pick(random, 8, 12);
        }
        cold = createOrders(random, workersInCold);
        dry = createOrders(random, WORKERS - workersInCold);
        surprises = createSurprises(random);
    }

    /** A normal worker prepares 10 orders an hour. So 70% to 120% of that is 7 to 12 orders for each worker. */
    private static Orders createOrders(SplittableRandom random, int workers) {
        int firstTruck = pick(random, 7 * workers, 12 * workers);
        int secondTruck = pick(random, 7 * workers, 12 * workers);
        int now = secondTruck * 70 / 100;       // 70%, rounded down
        return new Orders(firstTruck, now, secondTruck - now);
    }

    private Surprises createSurprises(SplittableRandom random) {
        List<NewOrder> newOrders = new ArrayList<>();
        addNewOrders(newOrders, random, Area.COLD, cold.secondTruckLater);
        addNewOrders(newOrders, random, Area.DRY, dry.secondTruckLater);

        List<SlowTime> slowTimes = new ArrayList<>();
        if (happens(random, 50)) {              // an area is slow from 14:00
            slowTimes.add(new SlowTime(pickArea(random), pick(random, 40, 70), 0, pickMinute(random, 15, 60)));
        }
        if (happens(random, 15)) {              // an area stops, between 14:10 and 16:00
            int from = pickMinute(random, 10, 100);
            slowTimes.add(new SlowTime(pickArea(random), 0, from, from + pickMinute(random, 10, 20)));
        }

        List<GoesHome> goHome = new ArrayList<>();
        if (happens(random, 10)) {              // a worker goes home, between 14:10 and 15:50
            goHome.add(new GoesHome(pick(random, 0, WORKERS - 1), pickMinute(random, 10, 110)));
        }
        return new Surprises(List.copyOf(newOrders), List.copyOf(slowTimes), List.copyOf(goHome));
    }

    /** 50% to 150% of the planned orders really come, each at its own time between 14:00 and 15:00. */
    private static void addNewOrders(List<NewOrder> newOrders, SplittableRandom random, Area area, int planned) {
        long count = Math.round(planned * pick(random, 50, 150) / 100.0);
        for (int i = 0; i < count; i++) {
            newOrders.add(new NewOrder(area, pick(random, 1, STEPS_IN_ONE_HOUR)));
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

    /** Creates a fresh shift at 14:00. We call it once for each player, so they all start with the same day. */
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
                + "New orders that really come: " + countNewOrders(Area.COLD) + " cold, " + countNewOrders(Area.DRY) + " dry");
        for (SlowTime slow : surprises.slowTimes()) {
            text.append("\n" + slow.area() + " works at " + slow.speedPercent() + "% from " + clock(slow.fromStep())
                    + " to " + clock(slow.toStep()));
        }
        for (GoesHome goesHome : surprises.goHome()) {
            text.append("\nWorker " + goesHome.workerNumber() + " goes home at " + clock(goesHome.step()));
        }
        return text.toString();
    }

    private long countNewOrders(Area area) {
        return surprises.newOrders().stream().filter(order -> order.area() == area).count();
    }

    /** Step 0 is 14:00, and step 300 is 14:30. */
    private static String clock(int step) {
        return "%d:%02d".formatted(14 + step / STEPS_IN_ONE_HOUR, step % STEPS_IN_ONE_HOUR / STEPS_IN_ONE_MINUTE);
    }

    /** Shows one day. Give a seed, or see the day of seed 2. */
    public static void main(String[] args) {
        long seed = args.length == 0 ? 2 : Long.parseLong(args[0]);
        HiddenWorld world = new HiddenWorld(seed);
        System.out.println("Seed " + seed + "\n" + world);

        Shift shift = world.createShift();
        ShiftPlayer player = new ShiftPlayer(shift, world.surprises);
        player.playOneHour();
        shift.leave(Truck.FIRST);
        player.playOneHour();
        shift.leave(Truck.SECOND);
        System.out.println("If nobody moves: " + shift.lateOrders + " late");
    }
}
