package com.roy.bluetoothglassesrouter;
import java.util.*;

/**
 * Display-attach trigger memory: tracks public presentation displays and
 * reports the first no-display -> display transition (the popup attach
 * trigger). SETTLE is the post-attach settle before the selector popup opens.
 * The former pre-attach evidence/restore roles (Remember/Restore, cooldown
 * buckets) were retired with those paths.
 */
final class DockMemory {
    static final long SETTLE = 1500;
    private Set<Integer> displays;
    private int pinned;

    // Power changes are not detach/attach. Count sleeping candidates for
    // ambiguity and Stop, but only allow an awake singleton to host UI.
    static final class Inventory {
        final Set<Integer> ids = new HashSet<>();
        private int awake = -1;

        void add(int id, boolean valid, int state, boolean presentation, boolean privateDisplay) {
            if (!candidate(id, valid, presentation, privateDisplay)) return;
            ids.add(id);
            if (state == 2 /* Display.STATE_ON */) awake = id;
        }

        boolean ready(int target) {
            return target > 0 && ids.size() == 1 && awake == target && ids.contains(target);
        }
    }

    static boolean candidate(int id, boolean valid, boolean presentation, boolean privateDisplay) {
        return id > 0 && valid && presentation && !privateDisplay;
    }

    private static int unique(Set<Integer> ids) {
        return ids.size() == 1 ? ids.iterator().next() : -1;
    }

    int pin() { return pinned; }

    private enum Offer { NONE, WAITING, SCHEDULED }
    private Offer offer = Offer.NONE;

    void offer() { offer = pinned > 0 ? Offer.WAITING : Offer.NONE; }
    void cancelOffer() { offer = Offer.NONE; }

    boolean schedule(Inventory current) {
        if (offer != Offer.WAITING || !current.ready(pinned)) return false;
        offer = Offer.SCHEDULED;
        return true;
    }

    int settle(Inventory current) {
        if (offer != Offer.SCHEDULED) return -1;
        cancelOffer();
        if (current.ready(pinned)) return pinned;
        if (unique(current.ids) == pinned) offer = Offer.WAITING;
        return -1;
    }

    DockMemory(Set<Integer> initial) {
        displays = new HashSet<>(initial);
        pinned = unique(initial);
    }

    String diagnostics(long now) {
        return "External displays: " + displays.size() + ". Docked: " + docked() + ".";
    }

    boolean docked() {
        return !displays.isEmpty();
    }

    /** First no-display -> display transition returns true (the attach trigger). */
    boolean displays(Set<Integer> current, long now) {
        boolean first = displays.isEmpty() && !current.isEmpty();
        if (first) pinned = unique(current);
        else if (unique(current) != pinned) pinned = -1; // never redirect until a real detach
        if (pinned < 0 || first) cancelOffer();
        displays = new HashSet<>(current);
        return first;
    }
}
