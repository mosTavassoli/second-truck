package secondtruck;

import java.util.List;
import secondtruck.Shift.Area;

/** One choice: how many workers go to which area. */
record Move(int workers, Area to) {

    /** The five choices. If two are equally good, the first one wins: fewer workers, then cold. */
    static final List<Move> ALL = List.of(
            new Move(0, Area.COLD),
            new Move(1, Area.COLD),
            new Move(1, Area.DRY),
            new Move(2, Area.COLD),
            new Move(2, Area.DRY));

    Area from() {
        return to == Area.COLD ? Area.DRY : Area.COLD;
    }

    @Override
    public String toString() {
        return workers == 0 ? "do nothing" : "send " + workers + " to " + to.name().toLowerCase();
    }
}
