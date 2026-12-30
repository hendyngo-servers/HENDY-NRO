import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reports whether the original binary map files required by Manager.initMap
 * are present. JSON manifests are metadata, not replacements for binary maps.
 */
public final class GameAssetPreflight {
    private static final Pattern ID = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)");
    private GameAssetPreflight() { }

    public static void main(String[] args) throws Exception {
        List<String> missing = new ArrayList<>();
        for (String root : List.of("data/girlkun/map", "data/girlkun/map1")) {
            Path base = Path.of(root);
            Path manifest = base.resolve("map_manifest.json");
            if (!Files.isRegularFile(manifest)) {
                missing.add(root + "/map_manifest.json");
                continue;
            }
            String json = Files.readString(manifest);
            Matcher matcher = ID.matcher(json);
            int ids = 0;
            while (matcher.find()) {
                ids++;
                Path tile = base.resolve("tile_map_data").resolve(matcher.group(1));
                if (!Files.isRegularFile(tile)) missing.add(tile.toString());
            }
            if (ids == 0) missing.add(root + "/map_manifest.json (no map IDs found)");
        }
        Path tileSet = Path.of("data/girlkun/map/tile_set_info");
        if (!Files.isRegularFile(tileSet)) missing.add(tileSet.toString());

        if (missing.isEmpty()) {
            System.out.println("PASS: binary map tile resources are present.");
        } else {
            System.err.println("BLOCKED: original binary map resources are missing:");
            for (String path : missing) System.err.println(" - " + path);
            System.err.println("Do not generate placeholder tile data for production; restore the matching original game-data package.");
            System.exit(2);
        }
    }
}
