package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.*;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг B — шилжилтийн 100% хамралт: шилжилт бүрд НЭГ тест.
 */
class GumballMachineTest {

    // ---------- Эхлэлийн шилжилтүүд ----------

    @Test
    void t00a_init_positive_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t00b_init_zero_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
    }

    // ---------- IDLE (4) ----------

    @Test
    void t01_idle_insertCoin_goesToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t04_idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- READY (5) ----------

    @Test
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t06_ready_ejectCoin_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t07_ready_turnCrank_manyLeft_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t08_ready_turnCrank_lastOne_goesToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t09_ready_refill_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test
    void t10_soldOut_insertCoin_returned() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t13_soldOut_refill_goesToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // ---------- refill(n <= 0) ----------

    @Test
    void t14_any_refillNonPositive_noChange() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---------- Регресс (Хэсэг C-гийн сөрөг жишээ) ----------

    /** Сөрөг жишээ: эхний бохь=1, [insertCoin, turnCrank] -> I3 зөрчигдсөн (SOLD_OUT боловч hasCoin=true). */
    @Test
    void regression_lastGumball_mustClearCoin() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin(), "I3: SOLD_OUT төлөвт hasCoin false байх ёстой");
    }
}
