package secondtruck;

import java.util.ArrayList;
import java.util.List;

/** What is true now: the workers, the orders that wait, and the late orders. It makes no decisions. */
class Shift {

    enum Area { COLD, DRY }

    enum Truck { FIRST, SECOND }

    static class Worker {
        Area area;
        final int speed;         // orders in one hour
        int walkingSteps;        // more than 0: the worker is walking
        Area moveTo;             // not null: walk there after the current order
        Truck truckOfOrder;      // the truck of the current order, or null when there is no order
        int workLeft;            // how much work the current order still needs
        boolean wentHome;

        Worker(Area area, int speed) {
            this.area = area;
            this.speed = speed;
        }
    }

    final List<Worker> workers = new ArrayList<>();
    private final int[][] waiting = new int[Truck.values().length][Area.values().length];
    int lateOrders;
    int step;                    // the time: 0 is 14:00, and one step is 6 seconds

    void addWorkers(Area area, int count, int speed) {
        for (int i = 0; i < count; i++) {
            workers.add(new Worker(area, speed));
        }
    }

    void addOrders(Truck truck, Area area, int count) {
        waiting[truck.ordinal()][area.ordinal()] += count;
    }

    /** Takes one waiting order for this truck. Returns false when there is none. */
    boolean takeOrder(Truck truck, Area area) {
        if (waiting[truck.ordinal()][area.ordinal()] == 0) {
            return false;
        }
        waiting[truck.ordinal()][area.ordinal()]--;
        return true;
    }

    /** The workers in this area who did not go home. */
    int countWorkers(Area area) {
        return (int) workers.stream().filter(worker -> !worker.wentHome && worker.area == area).count();
    }

    /** The orders for this truck that are not finished: the waiting ones, and the ones in the hands of workers. */
    int countOrders(Truck truck, Area area) {
        return waiting[truck.ordinal()][area.ordinal()] + countBusyWorkers(truck, area);
    }

    /** The workers who have an order for this truck in their hands. */
    int countBusyWorkers(Truck truck, Area area) {
        return (int) workers.stream().filter(worker -> worker.truckOfOrder == truck && worker.area == area).count();
    }

    /** The truck leaves. Every order that is not finished is late, and nobody works on it any more. */
    void leave(Truck truck) {
        // orders that nobody started
        for (Area area : Area.values()) {
            lateOrders += waiting[truck.ordinal()][area.ordinal()];
            waiting[truck.ordinal()][area.ordinal()] = 0;
        }
        // orders that a worker started but did not finish
        for (Worker worker : workers) {
            if (worker.truckOfOrder == truck) {
                lateOrders++;
                worker.truckOfOrder = null;
            }
        }
    }
}
