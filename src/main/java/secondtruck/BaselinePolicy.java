package secondtruck;

import secondtruck.Shift.Area;

/**
 * A good simple rule. It calculates how many orders miss the next truck for each choice, and takes the choice with the fewest.
 * It thinks that every worker has normal speed, and it does not look at the truck after the next one.
 */
class BaselinePolicy implements Policy {

    private static final int MINUTES_TO_NEXT_TRUCK = 60;
    private static final int MINUTES_FOR_ONE_ORDER = 6;
    private static final int MINUTES_TO_FINISH = 3;     // an order in the hands of a worker is half done on average
    private static final int MINUTES_TO_WALK = 12;
    private static final int SLOW_MINUTES = 30;         // a slow area has half speed for about 30 minutes

    @Override
    public Move choose(Situation situation) {
        Move best = null;
        for (Move move : Move.ALL) {
            if (situation.allows(move)
                    && (best == null || expectedLate(situation, move) < expectedLate(situation, best))) {
                best = move;
            }
        }
        return best;
    }

    /** How many orders will miss the next truck, in both areas together. */
    int expectedLate(Situation situation, Move move) {
        return expectedLate(situation, move, Area.COLD) + expectedLate(situation, move, Area.DRY);
    }

    private int expectedLate(Situation situation, Move move, Area area) {
        boolean slow = situation.slowArea() == area;
        // a worker who has an order in their hands finishes it first, and walks after that
        int busyMovers = Math.min(move.workers(), situation.busyWorkers(move.from()));
        int freeMovers = move.workers() - busyMovers;
        int ready;
        if (move.to() == area) {
            ready = situation.workers(area) * ordersOfOneWorker(0, slow)
                    + freeMovers * ordersOfOneWorker(MINUTES_TO_WALK, slow)
                    + busyMovers * ordersOfOneWorker(MINUTES_TO_FINISH + MINUTES_TO_WALK, slow);
        } else {
            ready = (situation.workers(area) - move.workers()) * ordersOfOneWorker(0, slow) + busyMovers;
        }
        return Math.max(0, situation.orders(area) - ready);
    }

    /** The whole orders that one worker finishes before the next truck. Two slow minutes count as one. */
    private static int ordersOfOneWorker(int startMinute, boolean slow) {
        int minutes = MINUTES_TO_NEXT_TRUCK - startMinute;
        if (slow) {
            minutes -= (SLOW_MINUTES - startMinute) / 2;
        }
        return minutes / MINUTES_FOR_ONE_ORDER;
    }
}
