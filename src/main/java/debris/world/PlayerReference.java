package debris.world;

import debris.cube.content.Player;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.util.LinkedHashSet;

public class PlayerReference {
    public transient Player player;
    public transient boolean isPlaying = false;
    public String playerName;
    public short pX, pY, pZ; //Last player position and index before game quit, for post-deserialization.
    @MonotonicNonNull protected Player backupPlayer; //If the player dies, this is serialized as the former player so the player data isn't entirely lost.

    public final LinkedHashSet<String> replicated = new LinkedHashSet<>(); //All unlocked cubes (crafting).
    public double wisdom = 0; //Increments whenever a cube falls.

    //This might be used Idk.
    PlayerReference() {}

    PlayerReference(Player player, String preferredName) {
        this.player = player;
        this.playerName = preferredName;
    }
}
