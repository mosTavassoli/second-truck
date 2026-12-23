package secondtruck;

import java.util.List;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Shift.Worker;
import secondtruck.Disruptions.WorkerDeparture;
import secondtruck.Disruptions.OrderArrival;

/** Lets time pass in a shift, and makes the disruptions happen. One step is 6 seconds. */
class ShiftSimulator {

    static final int STEPS_IN_ONE_MINUTE = 10;
    static final int STEPS_IN_ONE_HOUR = 60 * STEPS_IN_ONE_MINUTE;
    static final int STEPS_TO_WALK = 12 * STEPS_IN_ONE_MINUTE;

    /**
     * The work in one order. In each step a worker does speed x percent.
     * Normal: 10 x 100 = 1,000, so one order takes 60 steps, or 6 minutes. At half speed it takes 12 minutes.
     */
    static final int WORK_IN_ONE_ORDER = 60_000;

    private final Shift shift;
    private final Disruptions disruptions;

    ShiftSimulator(Shift shift, Disruptions disruptions) {
        this.shift = shift;
        this.disruptions = disruptions;
    }

    void simulateOneHour() {
        for (int i = 0; i < STEPS_IN_ONE_HOUR; i++) {
            simulateOneStep();
        }
    }

    void simulateOneStep() {
        for (Worker worker : shift.workers) {
            if (!worker.wentHome) {
                workOrWalk(worker);
            }
        }
        shift.step++;
        // disruptions come after the work, so at 15:00 they happen before the next move
        for (WorkerDeparture departure : disruptions.workerDepartures()) {
            if (departure.step() == shift.step) {
                sendHome(shift.workers.get(departure.workerNumber()));
            }
        }
        for (OrderArrival order : disruptions.orderArrivals()) {
            if (order.step() == shift.step) {
                shift.addOrders(Truck.SECOND, order.area(), 1);
            }
        }
    }

    /** Sends workers to the other area. The first workers in the list go first. Workers who are walking do not count. */
    void move(int count, Area to) {
        if (count == 0) {
            return;
        }
        List<Worker> others = shift.workers.stream()
                .filter(worker -> !worker.wentHome)
                .filter(worker -> worker.area != to && worker.moveTo == null && worker.walkingSteps == 0)
                .toList();
        if (count >= others.size()) {
            throw new IllegalArgumentException("Each area must keep at least one worker");
        }
        others.subList(0, count).forEach(worker -> worker.moveTo = to);
    }

    /** An order that is not finished goes back. Another worker must start it again. */
    private void sendHome(Worker worker) {
        worker.wentHome = true;
        if (worker.truckOfOrder != null) {
            shift.addOrders(worker.truckOfOrder, worker.area, 1);
            worker.truckOfOrder = null;
        }
    }

    private void workOrWalk(Worker worker) {
        if (worker.truckOfOrder == null && worker.moveTo != null) {
            worker.area = worker.moveTo;
            worker.moveTo = null;
            worker.walkingSteps = STEPS_TO_WALK;
        }
        if (worker.walkingSteps > 0) {
            worker.walkingSteps--;
            return;
        }
        int percent = disruptions.speedPercent(worker.area, shift.step);
        if (percent == 0) {
            return;                             // the area stopped, so nobody works or starts an order
        }
        if (worker.truckOfOrder == null) {
            startNextOrder(worker);
        }
        if (worker.truckOfOrder != null) {
            worker.workLeft -= worker.speed * percent;
            if (worker.workLeft <= 0) {
                worker.truckOfOrder = null;     // finished
            }
        }
    }

    /** The first truck is always more urgent than the second. */
    private void startNextOrder(Worker worker) {
        for (Truck truck : Truck.values()) {
            if (shift.takeOrder(truck, worker.area)) {
                worker.truckOfOrder = truck;
                worker.workLeft = WORK_IN_ONE_ORDER;
                return;
            }
        }
    }
}
