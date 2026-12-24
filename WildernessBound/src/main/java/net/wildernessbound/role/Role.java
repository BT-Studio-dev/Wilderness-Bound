package net.wildernessbound.role;

import java.util.Locale;

/**
 * The complete role list of Wilderness Bound.
 *
 * <p>Only these four roles exist. There is deliberately NO "owner" role
 * and NO "ban" role - banning is a permission ({@code wildernessbound.ban}),
 * not a role.</p>
 */
public enum Role {
    PLAYER("player", "Player"),
    HELPER("helper", "Helper"),
    MODERATOR("moderator", "Moderator"),
    ADMIN("admin", "Admin");

    private final String id;
    private final String displayName;

    Role(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    /** @return the role for the given name, or {@link #PLAYER} when unknown. */
    public static Role fromString(String input) {
        if (input == null) {
            return PLAYER;
        }
        return switch (input.toLowerCase(Locale.ROOT)) {
            case "player", "default", "member" -> PLAYER;
            case "helper", "trial" -> HELPER;
            case "moderator", "mod" -> MODERATOR;
            case "admin", "administrator" -> ADMIN;
            default -> PLAYER;
        };
    }

    public static boolean isValid(String input) {
        if (input == null) {
            return false;
        }
        String s = input.toLowerCase(Locale.ROOT);
        return s.equals("player") || s.equals("helper") || s.equals("moderator")
            || s.equals("mod") || s.equals("admin") || s.equals("administrator");
    }

    public static String allIds() {
        return "player, helper, moderator, admin";
    }
}
