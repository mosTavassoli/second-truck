package secondtruck;

import java.util.Arrays;
import java.util.SplittableRandom;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;

/** Creates one day from a seed. The same seed always gives the same day. The players cannot see everything in here. */
class HiddenWorld {

    static final int WORKERS = 10;

    /** The orders of one area. Some orders for the second truck are not there yet at 14:00. */
    record Orders(int firstTruck, int secondTruckNow, int secondTruckLater) { }

    final int workersInCold;
    private final int[] speeds = new int[WORKERS];      // hidden: the players only know "about 10 an hour"
    final Orders cold;
    final Orders dry;

    HiddenWorld(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        workersInCold = pick(random, 3, 7);
        for (int i = 0; i < WORKERS; i++) {
            speeds[i] = pick(random, 8, 12);
        }
        cold = createOrders(random, workersInCold);
        dry = createOrders(random, WORKERS - workersInCold);
    }

    /** A normal worker prepares 10 orders an hour. So 70% to 120% of that is 7 to 12 orders for each worker. */
    private static Orders createOrders(SplittableRandom random, int workers) {
        int firstTruck = pick(random, 7 * workers, 12 * workers);
        int secondTruck = pick(random, 7 * workers, 12 * workers);
        int now = secondTruck * 70 / 100;       // 70%, rounded down
        return new Orders(firstTruck, now, secondTruck - now);
    }

    /** Picks a whole number from min to max. Every number has the same chance. */
    private static int pick(SplittableRandom random, int min, int max) {
        return random.nextInt(min, max + 1);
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
        return "Cold: " + workersInCold + " workers, " + cold + "\n"
                + "Dry:  " + (WORKERS - workersInCold) + " workers, " + dry + "\n"
                + "Hidden speeds: " + Arrays.toString(speeds);
    }

    public static void main(String[] args) {
        for (int seed = 1; seed <= 2; seed++) {
            System.out.println("Seed " + seed + "\n" + new HiddenWorld(seed) + "\n");
        }
    }
}
