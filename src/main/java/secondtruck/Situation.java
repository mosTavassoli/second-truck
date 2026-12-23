package secondtruck;

import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;

/**
 * What a policy can see when it decides. The hidden numbers, like the real speed of a worker, are not in here.
 * The orders are the unfinished ones for the next truck. Busy workers have one of these orders in their hands.
 * The slow area is null when no area is slow. Use it only at 14:00 and 15:00, when nobody is walking.
 */
record Situation(int coldWorkers, int coldBusy, int coldOrders, int dryWorkers, int dryBusy, int dryOrders, Area slowArea) {

    static Situation of(Shift shift, Truck nextTruck, Area slowArea) {
        return new Situation(
                shift.countWorkers(Area.COLD),
                shift.countBusyWorkers(nextTruck, Area.COLD),
                shift.countOrders(nextTruck, Area.COLD),
                shift.countWorkers(Area.DRY),
                shift.countBusyWorkers(nextTruck, Area.DRY),
                shift.countOrders(nextTruck, Area.DRY),
                slowArea);
    }

    int workers(Area area) {
        return area == Area.COLD ? coldWorkers : dryWorkers;
    }

    int busyWorkers(Area area) {
        return area == Area.COLD ? coldBusy : dryBusy;
    }

    int orders(Area area) {
        return area == Area.COLD ? coldOrders : dryOrders;
    }

    /** A move may not leave an area empty. "Do nothing" is always allowed. */
    boolean allows(Move move) {
        return move.workers() == 0 || move.workers() < workers(move.from());
    }
}
