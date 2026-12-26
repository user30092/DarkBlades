package com.darkworld.coremod.darkmixin;

import java.util.LinkedHashMap;
import java.util.Map;

/** Counts required patches per target class and fails closed on mapping drift. */
public final class DarkMixinAudit {
    private static final Map<String, Integer> EXPECTED = new LinkedHashMap<String, Integer>();
    private static final Map<String, Integer> APPLIED = new LinkedHashMap<String, Integer>();

    private DarkMixinAudit() { }

    public static synchronized void expect(String id, int count) {
        if (id == null || id.length() == 0 || count < 0) {
            throw new IllegalArgumentException("Invalid DarkMixin audit expectation");
        }
        Integer existing = EXPECTED.get(id);
        if (existing != null && existing.intValue() != count) {
            throw new IllegalStateException("Conflicting DarkMixin audit expectation for " + id);
        }
        EXPECTED.put(id, Integer.valueOf(count));
        if (!APPLIED.containsKey(id)) APPLIED.put(id, Integer.valueOf(0));
    }

    public static synchronized void applied(String id) {
        if (!EXPECTED.containsKey(id)) {
            throw new IllegalStateException("Unregistered DarkMixin injection: " + id);
        }
        Integer current = APPLIED.get(id);
        APPLIED.put(id, Integer.valueOf(current == null ? 1 : current.intValue() + 1));
    }

    public static synchronized void verifyRequired(String prefix) {
        for (Map.Entry<String, Integer> entry : EXPECTED.entrySet()) {
            if (!entry.getKey().startsWith(prefix)) continue;
            int actual = APPLIED.containsKey(entry.getKey())
                ? APPLIED.get(entry.getKey()).intValue() : 0;
            if (actual != entry.getValue().intValue()) {
                throw new IllegalStateException("DarkMixin injection mismatch for "
                    + entry.getKey() + ": expected " + entry.getValue()
                    + ", applied " + actual);
            }
        }
    }

    public static synchronized void verifyRequired() {
        verifyRequired("");
    }

    public static synchronized String report() {
        StringBuilder out = new StringBuilder("DarkMixin audit");
        for (Map.Entry<String, Integer> entry : EXPECTED.entrySet()) {
            int actual = APPLIED.containsKey(entry.getKey())
                ? APPLIED.get(entry.getKey()).intValue() : 0;
            out.append("\n - ").append(entry.getKey()).append(": ")
                .append(actual).append('/').append(entry.getValue());
        }
        return out.toString();
    }
}
