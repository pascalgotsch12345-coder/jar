package me.anarchy;

import static me.anarchy.Setting.bool;
import static me.anarchy.Setting.num;

public class Settings {
    static final Setting flySpeed = num("Speed", 0.6, 0.2, 3, 0.2);
    static final Setting flyVertical = num("Up/down speed", 0.4, 0.2, 2, 0.2);
    static final Setting flySprint = bool("Sprint = 2x speed", true);

    static final Setting auraRange = num("Range", 3, 2, 5, 0.25);
    static final Setting auraPlayers = bool("Hit players", true);
    static final Setting auraMobs = bool("Hit mobs", true);
    static final Setting auraPets = bool("Spare pets + villagers", true);

    static final Setting fallDistance = num("Trigger height", 0.5, 0.5, 1, 0.5);
    static final Setting sprintAll = bool("All directions", false);
    static final Setting brightIcon = bool("Show effect icon", false);

    static final Setting camSpeed = num("Speed", 0.8, 0.2, 3, 0.2);
    static final Setting camStopOnHit = bool("Exit when hit", true);

    static final Setting chunkMin = num("Min chests+hoppers", 50, 5, 200, 5);
    static final Setting chunkBeams = bool("Beams", true);
    static final Setting chunkMarkers = num("Screen markers", 3, 0, 5, 1);

    static final Setting playerY = num("Below Y", 0, -64, 320, 16);
    static final Setting playerBoxes = bool("Boxes", true);
    static final Setting playerLines = bool("Lines", true);
    static final Setting playerBeams = bool("Beams", true);

    static Setting[] of(AnarchyClient.Module m) {
        return switch (m) {
            case FLY -> new Setting[]{flySpeed, flyVertical, flySprint};
            case KILLAURA -> new Setting[]{auraRange, auraPlayers, auraMobs, auraPets};
            case NOFALL -> new Setting[]{fallDistance};
            case SPRINT -> new Setting[]{sprintAll};
            case FULLBRIGHT -> new Setting[]{brightIcon};
            case FREECAM -> new Setting[]{camSpeed, camStopOnHit};
            case CHUNKFINDER -> new Setting[]{chunkMin, chunkBeams, chunkMarkers};
            case PLAYERFINDER -> new Setting[]{playerY, playerBoxes, playerLines, playerBeams};
        };
    }
}
