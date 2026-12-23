package secondtruck;

import static secondtruck.Shift.Area.COLD;
import static secondtruck.Shift.Area.DRY;
import static secondtruck.Shift.Truck.FIRST;
import static secondtruck.Shift.Truck.SECOND;

/** The example from docs/1-the-idea.md. */
class WorkedExample {

    private static Shift createShift() {
        Shift shift = new Shift();
        shift.addWorkers(COLD, 2, 10);
        shift.addWorkers(DRY, 3, 10);
        shift.addOrders(FIRST, COLD, 28);
        shift.addOrders(FIRST, DRY, 20);
        shift.addOrders(SECOND, COLD, 10);
        shift.addOrders(SECOND, DRY, 30);
        return shift;
    }

    /** Simulates the example and returns all late orders. The numbers say how many workers move. */
    static int lateOrders(int toColdAt14, int toDryAt15) {
        Shift shift = createShift();
        ShiftSimulator simulator = new ShiftSimulator(shift, Disruptions.NONE);

        simulator.move(toColdAt14, COLD);   // 14:00
        simulator.simulateOneHour();
        shift.leave(FIRST);                 // 15:00
        simulator.move(toDryAt15, DRY);
        simulator.simulateOneHour();
        shift.leave(SECOND);                // 16:00
        return shift.lateOrders;
    }

    /** The same example, but now the baseline policy chooses the moves. */
    static int lateOrdersWithBaseline() {
        Shift shift = createShift();
        ShiftSimulator simulator = new ShiftSimulator(shift, Disruptions.NONE);

        Move at14 = chooseAndExplain("14:00", Situation.of(shift, FIRST, null));
        simulator.move(at14.workers(), at14.to());
        simulator.simulateOneHour();
        shift.leave(FIRST);
        Move at15 = chooseAndExplain("15:00", Situation.of(shift, SECOND, null));
        simulator.move(at15.workers(), at15.to());
        simulator.simulateOneHour();
        shift.leave(SECOND);
        return shift.lateOrders;
    }

    private static Move chooseAndExplain(String time, Situation situation) {
        BaselinePolicy policy = new BaselinePolicy();
        Move choice = policy.choose(situation);
        System.out.println(time + ", orders that miss the next truck:");
        for (Move move : Move.ALL) {
            String result = situation.allows(move) ? policy.expectedLate(situation, move) + " late" : "not allowed";
            System.out.println("  " + move + ": " + result + (move.equals(choice) ? "  <- the choice" : ""));
        }
        return choice;
    }

    public static void main(String[] args) {
        System.out.println("A. Do nothing:                    " + lateOrders(0, 0) + " late");
        System.out.println("B. Send 1 to cold:                " + lateOrders(1, 0) + " late");
        System.out.println("C. Send 1 to cold, then 1 to dry: " + lateOrders(1, 1) + " late");
        System.out.println("D. Send 1 to cold, then 2 to dry: " + lateOrders(1, 2) + " late");
        System.out.println();
        System.out.println("The baseline policy chooses by itself.");
        System.out.println("Total: " + lateOrdersWithBaseline() + " late");
    }
}
