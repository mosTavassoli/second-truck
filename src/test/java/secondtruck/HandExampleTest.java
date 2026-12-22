package secondtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** The program must give the same numbers as the example we calculated by hand. */
class HandExampleTest {

    @Test
    void choiceA_doNothing() {
        assertEquals(8, HandExample.lateOrders(0, 0));
    }

    @Test
    void choiceB_moveOne() {
        assertEquals(10, HandExample.lateOrders(1, 0));
    }

    @Test
    void choiceC_moveOneAndBack() {
        assertEquals(2, HandExample.lateOrders(1, 1));
    }

    @Test
    void choiceD_moveOneAndSendTwoBack() {
        assertEquals(0, HandExample.lateOrders(1, 2));
    }

    @Test
    void anAreaMustKeepOneWorker() {
        assertThrows(IllegalArgumentException.class, () -> HandExample.lateOrders(3, 0));
    }
}
