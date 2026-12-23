package secondtruck;

import java.util.List;
import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;
import secondtruck.Shift.Worker;

/** Lets time pass in a shift. One step is 6 seconds. */
class ShiftPlayer {

    static final int STEPS_IN_ONE_HOUR = 600;
    static final int STEPS_TO_WALK = 120;       // 12 minutes

    /** The work in one order. A worker with speed 10 does 10 in each step, so one order takes 60 steps, or 6 minutes. */
    static final int WORK_IN_ONE_ORDER = 600;

    private final Shift shift;

    ShiftPlayer(Shift shift) {
        this.shift = shift;
    }

    void playOneHour() {
        for (int step = 0; step < STEPS_IN_ONE_HOUR; step++) {
            playOneStep();
        }
    }

    void playOneStep() {
        for (Worker worker : shift.workers) {
            playOneStep(worker);
        }
    }

    /** Sends workers to the other area. The first workers in the list go first. Workers who are walking do not count. */
    void move(int count, Area to) {
        List<Worker> others = shift.workers.stream()
                .filter(worker -> worker.area != to && worker.moveTo == null && worker.walkingSteps == 0)
                .toList();
        if (count >= others.size()) {
            throw new IllegalArgumentException("Each area must keep at least one worker");
        }
        others.subList(0, count).forEach(worker -> worker.moveTo = to);
    }

    private void playOneStep(Worker worker) {
        if (worker.truckOfOrder == null && worker.moveTo != null) {
            worker.area = worker.moveTo;
            worker.moveTo = null;
            worker.walkingSteps = STEPS_TO_WALK;
        }
        if (worker.walkingSteps > 0) {
            worker.walkingSteps--;
            return;
        }
        if (worker.truckOfOrder == null) {
            startNextOrder(worker);
        }
        if (worker.truckOfOrder != null) {
            worker.workLeft -= worker.speed;
            if (worker.workLeft <= 0) {
                worker.truckOfOrder = null;            // finished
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
