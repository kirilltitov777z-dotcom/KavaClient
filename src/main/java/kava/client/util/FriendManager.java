package kava.client.util;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class FriendManager {
    private static final Set<String> FRIENDS = new HashSet<>();

    private FriendManager() {
    }

    public static boolean isFriend(String name) {
        return FRIENDS.contains(name);
    }

    public static void add(String name) {
        FRIENDS.add(name);
    }

    public static void remove(String name) {
        FRIENDS.remove(name);
    }

    public static void toggle(String name) {
        if (!FRIENDS.remove(name)) {
            FRIENDS.add(name);
        }
    }

    public static Set<String> all() {
        return Collections.unmodifiableSet(FRIENDS);
    }
}
