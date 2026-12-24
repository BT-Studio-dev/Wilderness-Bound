package net.wildernessbound.mode;

import java.util.Locale;

/** The five game modes of Wilderness Bound. */
public enum Mode {
    LOBBY("lobby"),
    SURVIVAL("survival"),
    PVP("pvp"),
    DUEL("duel"),
    ONEBLOCK("oneblock");

    private final String id;

    Mode(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /** World name from config, e.g. modes.lobby.world. */
    public String worldPath() {
        return "modes." + id + ".world";
    }

    public String gamemodePath() {
        return "modes." + id + ".gamemode";
    }

    public static Mode fromString(String input) {
        if (input == null) {
            return null;
        }
        return switch (input.toLowerCase(Locale.ROOT)) {
            case "lobby", "hub", "spawn" -> LOBBY;
            case "survival", "smp" -> SURVIVAL;
            case "pvp", "fight" -> PVP;
            case "duel", "duels" -> DUEL;
            case "oneblock", "one-block", "one_block" -> ONEBLOCK;
            default -> null;
        };
    }

    public static String ids() {
        return "lobby, survival, pvp, duel, oneblock";
    }
}
