package secondtruck;

/** A way to decide. It sees only the situation, never the hidden numbers. */
interface Policy {

    Move choose(Situation situation);
}
