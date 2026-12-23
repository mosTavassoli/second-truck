package secondtruck;

import secondtruck.Shift.Area;
import secondtruck.Shift.Truck;

/** Lets each policy decide on the same days, and compares the late orders. */
class Experiment {

    static final int PRACTICE_DAYS = 200;

    static final Policy DO_NOTHING = situation -> Move.ALL.get(0);

    /** Simulates one day. The policy decides at 14:00 and at 15:00. Returns all late orders. */
    static int lateOrders(ScenarioGenerator scenario, Policy policy) {
        return lateOrders(scenario, policy, policy);
    }

    /**
     * The fewest late orders that are possible on this day. We try every pair of moves and look at the result.
     * No policy can do better, because this one knows the future.
     */
    static int bestPossible(ScenarioGenerator scenario) {
        int best = Integer.MAX_VALUE;
        for (Move first : Move.ALL) {
            for (Move second : Move.ALL) {
                best = Math.min(best, lateOrders(scenario, moveIfAllowed(first), moveIfAllowed(second)));
            }
        }
        return best;
    }

    private static Policy moveIfAllowed(Move move) {
        return situation -> situation.allows(move) ? move : DO_NOTHING.choose(situation);
    }

    private static int lateOrders(ScenarioGenerator scenario, Policy at14, Policy at15) {
        Shift shift = scenario.createShift();
        ShiftSimulator simulator = new ShiftSimulator(shift, scenario.disruptions);

        decide(simulator, at14, Situation.of(shift, Truck.FIRST, slowAreaAt14(scenario)));
        simulator.simulateOneHour();
        shift.leave(Truck.FIRST);
        decide(simulator, at15, Situation.of(shift, Truck.SECOND, null));       // a slow time is always over at 15:00
        simulator.simulateOneHour();
        shift.leave(Truck.SECOND);
        return shift.lateOrders;
    }

    private static void decide(ShiftSimulator simulator, Policy policy, Situation situation) {
        Move move = policy.choose(situation);
        if (!Move.ALL.contains(move) || !situation.allows(move)) {
            throw new IllegalArgumentException("This move is not allowed: " + move);
        }
        simulator.move(move.workers(), move.to());
    }

    private static Area slowAreaAt14(ScenarioGenerator scenario) {
        for (Disruptions.Slowdown slowdown : scenario.disruptions.slowdowns()) {
            if (slowdown.fromStep() == 0) {
                return slowdown.area();
            }
        }
        return null;
    }

    public static void main(String[] args) {
        int nothing = 0;
        int baseline = 0;
        int best = 0;
        for (int seed = 1; seed <= PRACTICE_DAYS; seed++) {
            ScenarioGenerator scenario = new ScenarioGenerator(seed);
            nothing += lateOrders(scenario, DO_NOTHING);
            baseline += lateOrders(scenario, new BaselinePolicy());
            best += bestPossible(scenario);
        }
        System.out.println("Late orders on " + PRACTICE_DAYS + " practice days");
        System.out.println("  Do nothing:    " + nothing);
        System.out.println("  Baseline:      " + baseline);
        System.out.println("  Best possible: " + best);
        System.out.println("The baseline has " + (baseline - best) + " late orders that somebody could have saved.");
    }
}
