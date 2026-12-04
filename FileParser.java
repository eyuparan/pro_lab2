import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FileParser {

private static final Map<Character, Supplier<Tile>> TILE_FACTORIES = new HashMap<>();
private static final Map<String, Supplier<Chassis>> CHASSIS_FACTORIES = new HashMap<>();
private static final Map<String, Function<String[], Command>> COMMAND_FACTORIES = new HashMap<>();

static {
TILE_FACTORIES.put('.', PlainTile::new);
TILE_FACTORIES.put('T', StormTile::new);
TILE_FACTORIES.put('K', RockTile::new);
TILE_FACTORIES.put('~', LakeTile::new);
TILE_FACTORIES.put('I', IceTile::new);
TILE_FACTORIES.put('X', ObstacleTile::new);
TILE_FACTORIES.put('H', RampTile::new);
TILE_FACTORIES.put('B', SwampTile::new);

CHASSIS_FACTORIES.put("KIZAKLI", KizakliChassis::new);
CHASSIS_FACTORIES.put("PALETLI", PaletliChassis::new);
CHASSIS_FACTORIES.put("HAVALI", HavaliChassis::new);
CHASSIS_FACTORIES.put("SICRAYAN", SicrayanChassis::new);
CHASSIS_FACTORIES.put("YUZEN", YuzenChassis::new);

COMMAND_FACTORIES.put("SAG", parts -> new TurnRightCommand());
COMMAND_FACTORIES.put("SOL", parts -> new TurnLeftCommand());
COMMAND_FACTORIES.put("ILERI", parts -> {
int steps = Integer.parseInt(parts[1]);
return new MoveForwardCommand(steps);
});
}

public static SimulationWorld loadMap(String filePath) throws SimulationException, IOException {
int[] meta = new int[3];
boolean[] inMap = new boolean[]{false};
int[] currentRow = new int[]{0};

SimulationWorld[] worldHolder = new SimulationWorld[1];
Map<Integer, Chassis> chassisMap = new HashMap<>();
Map<Integer, int[]> robotPositions = new HashMap<>();

try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
List<String> lines = reader.lines().collect(Collectors.toList());

IntStream.range(0, lines.size()).forEach(idx -> {
int lineNum = idx + 1;
String trimmed = lines.get(idx).trim();

boolean skip = trimmed.isEmpty() || trimmed.startsWith("#");
ConditionHandler.when(!skip).then(() -> {
ConditionHandler.when(inMap[0])
.then(() -> parseMapRow(trimmed, lineNum, meta[0], meta[1], currentRow[0]++, worldHolder[0], robotPositions))
.otherwise(() -> parseHeaderLine(trimmed, lineNum, meta, inMap, worldHolder, chassisMap))
.run();
}).run();
});
}

IntStream.rangeClosed(1, 9).forEach(id -> {
ConditionHandler.when(chassisMap.containsKey(id)).then(() -> {
int[] pos = robotPositions.get(id);
ConditionHandler.when(pos != null)
.then(() -> worldHolder[0].addRobot(new Robot(id, chassisMap.get(id), pos[0], pos[1], meta[2])))
.run();
}).run();
});

return worldHolder[0];
}

private static void parseHeaderLine(String line, int lineNum, int[] meta, boolean[] inMap,
SimulationWorld[] worldHolder, Map<Integer, Chassis> chassisMap) {
String[] parts = line.split("\\s+");
String key = parts[0];

Map<String, Runnable> handlers = new HashMap<>();
handlers.put("BOYUT", () -> {
meta[0] = Integer.parseInt(parts[1]);
meta[1] = Integer.parseInt(parts[2]);
worldHolder[0] = new SimulationWorld(meta[0], meta[1]);
});
handlers.put("ENERJI", () -> meta[2] = Integer.parseInt(parts[1]));
handlers.put("ROBOT", () -> {
int id = Integer.parseInt(parts[1]);
String chassisType = parts[2];
Supplier<Chassis> factory = CHASSIS_FACTORIES.get(chassisType);
ConditionHandler.when(factory != null)
.then(() -> chassisMap.put(id, factory.get()))
.run();
});
handlers.put("HARITA", () -> inMap[0] = true);

Runnable handler = handlers.get(key);
ConditionHandler.when(handler != null).then(handler::run).run();
}

private static void parseMapRow(String line, int lineNum, int width, int height, int row,
SimulationWorld world, Map<Integer, int[]> robotPositions) {
IntStream.range(0, Math.min(line.length(), width)).forEach(col -> {
char ch = line.charAt(col);
Supplier<Tile> tileFactory = TILE_FACTORIES.get(ch);

ConditionHandler.when(tileFactory != null)
.then(() -> world.setTile(col, row, tileFactory.get()))
.otherwise(() -> {
boolean isDigit = Character.isDigit(ch);
ConditionHandler.when(isDigit).then(() -> {
int rId = Character.getNumericValue(ch);
robotPositions.put(rId, new int[]{col, row});
world.setTile(col, row, new PlainTile());
}).run();
})
.run();
});
}

public static List<Command> loadCommands(String filePath) throws SimulationException, IOException {
List<Command> commands = new ArrayList<>();

try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
List<String> lines = reader.lines().collect(Collectors.toList());

lines.forEach(rawLine -> {
String trimmed = rawLine.trim();
boolean valid = !trimmed.isEmpty() && !trimmed.startsWith("#");

ConditionHandler.when(valid).then(() -> {
String[] parts = trimmed.split("\\s+");
Function<String[], Command> creator = COMMAND_FACTORIES.get(parts[0]);
ConditionHandler.when(creator != null)
.then(() -> commands.add(creator.apply(parts)))
.run();
}).run();
});
}

return commands;
}
}

