package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C — мини bounded model checker.
 * 4 event, гүн 0..5 (iterative deepening), эхний бохь {0, 1, 3}.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантын нэр, зөрчилгүй бол null. */
    static String violated(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1 (gumballs >= 0)";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3 (hasCoin <=> READY)";
        return null;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long runs = 0, nonEmpty = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {          // iterative deepening
            int total = (int) Math.pow(EVENTS.length, depth);
            for (int init : INITIAL) {
                for (int code = 0; code < total; code++) {
                    int[] seq = new int[depth];
                    for (int i = 0, c = code; i < depth; i++, c /= EVENTS.length) {
                        seq[depth - 1 - i] = c % EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(init);
                    for (int e : seq) apply(m, e);
                    runs++;
                    if (depth > 0) nonEmpty++;

                    String bad = violated(m);
                    if (bad != null) {
                        violations++;
                        if (shortest == null) {                      // эхний олдсон = хамгийн богино
                            shortest = "эхний бохь=" + init + ", дараалал=" + describe(seq)
                                     + " (урт " + depth + "), зөрчсөн: " + bad
                                     + " -> state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                     + ", gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (гүн 0.." + MAX_DEPTH + ", эхлэл {0,1,3}) ===");
        System.out.println("Нийт гүйцэтгэл (хоосон дараалал орсон): " + runs);
        System.out.println("Шалгасан хоосон биш дараалал: " + nonEmpty);
        System.out.println("Зөрчилтэй дараалал: " + violations);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "байхгүй" : shortest));

        assertEquals(0, violations, "Инвариант зөрчигдсөн! Хамгийн богино сөрөг жишээ: " + shortest);
    }

    static String describe(int[] seq) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(EVENTS[seq[i]]);
        }
        return sb.append("]").toString();
    }
}
