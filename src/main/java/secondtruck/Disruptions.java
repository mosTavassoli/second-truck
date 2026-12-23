package secondtruck;

import java.util.List;
import secondtruck.Shift.Area;

/** What will go differently than planned in one shift. Every step is counted from 14:00. An empty list means: nothing happens. */
record Disruptions(List<OrderArrival> orderArrivals, List<Slowdown> slowdowns, List<WorkerDeparture> workerDepartures) {

    static final Disruptions NONE = new Disruptions(List.of(), List.of(), List.of());

    /** One new order for the second truck. */
    record OrderArrival(Area area, int step) { }

    /** An area works slower from one step to another. 50 means half speed, and 0 means that the area stops. */
    record Slowdown(Area area, int speedPercent, int fromStep, int toStep) { }

    /** The worker leaves and does not come back. The number is the place in the list of workers. */
    record WorkerDeparture(int workerNumber, int step) { }

    /** 100 is normal speed. If an area is slow and also stops, it stops. */
    int speedPercent(Area area, int step) {
        int percent = 100;
        for (Slowdown slow : slowdowns) {
            if (slow.area == area && slow.fromStep <= step && step < slow.toStep) {
                percent = Math.min(percent, slow.speedPercent);
            }
        }
        return percent;
    }
}
