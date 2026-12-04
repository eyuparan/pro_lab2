import java.util.ArrayList;
import java.util.List;

public class SimulationWorld {
private final int width;
private final int height;
private final Tile[][] grid;
private final List<Robot> robots;
private int deliveredCount;

public SimulationWorld(int width, int height) {
this.width = width;
this.height = height;
this.grid = new Tile[height][width];
this.robots = new ArrayList<>();
this.deliveredCount = 0;
}

public int getWidth() { return width; }
public int getHeight() { return height; }
public Tile[][] getGrid() { return grid; }
public List<Robot> getRobots() { return robots; }
public int getDeliveredCount() { return deliveredCount; }

public void setTile(int x, int y, Tile tile) {
grid[y][x] = tile;
}

public Tile getTile(int x, int y) {
return grid[y][x];
}

public void addRobot(Robot robot) {
robots.add(robot);
}

public boolean isInside(int x, int y) {
return (x >= 0) && (x < width) && (y >= 0) && (y < height);
}

public boolean isCellOccupied(int x, int y) {
return robots.stream()
.filter(r -> r.getStatus() != RobotStatus.TESLIM)
.anyMatch(r -> r.getX() == x && r.getY() == y);
}

public void executeMoveForward(Robot robot, int steps) {
processStepRecursively(robot, steps);
}

private void processStepRecursively(Robot robot, int remainingSteps) {
boolean shouldStop = (remainingSteps <= 0) || (!robot.isActive());

ConditionHandler.when(shouldStop)
.otherwise(() -> {
boolean stepSuccess = executeSingleStep(robot);
ConditionHandler.when(stepSuccess)
.then(() -> processStepRecursively(robot, remainingSteps - 1))
.run();
})
.run();
}

private boolean executeSingleStep(Robot robot) {
boolean[] canContinue = new boolean[]{false};

int dx = robot.getDirection().getDx();
int dy = robot.getDirection().getDy();
int targetX = robot.getX() + dx;
int targetY = robot.getY() + dy;

boolean isBlocked = (!isInside(targetX, targetY)) || isCellOccupied(targetX, targetY);

ConditionHandler.when(isBlocked)
.otherwise(() -> {
Tile targetTile = getTile(targetX, targetY);
StepResult result = targetTile.evaluateEntry(robot.getChassis());

ConditionHandler.when(result.isSuccess())
.then(() -> handleSuccessfulEntry(robot, targetTile, result, dx, dy, targetX, targetY, canContinue))
.run();
})
.run();

return canContinue[0];
}

private void handleSuccessfulEntry(Robot robot, Tile targetTile, StepResult result,
int dx, int dy, int targetX, int targetY, boolean[] canContinue) {
ConditionHandler.when(result.isLeap())
.then(() -> canContinue[0] = handleLeap(robot, targetX + dx, targetY + dy, result.getEnergyCost()))
.otherwise(() -> {
ConditionHandler.when(result.shouldCancelRemaining())
.then(() -> {
robot.consumeEnergy(result.getEnergyCost());
canContinue[0] = false;
})
.otherwise(() -> {
boolean paid = robot.consumeEnergy(result.getEnergyCost());
ConditionHandler.when(paid)
.then(() -> {
robot.moveTo(targetX, targetY);
targetTile.onArrived(this, robot);

ConditionHandler.when(result.isSlide())
.then(() -> slideRecursively(robot, dx, dy))
.run();

canContinue[0] = robot.isActive();
})
.run();
})
.run();
})
.run();
}

private boolean handleLeap(Robot robot, int landX, int landY, int cost) {
boolean[] leapSuccess = new boolean[]{false};
boolean validLanding = isInside(landX, landY) && (!isCellOccupied(landX, landY)) && getTile(landX, landY).isStandable();

ConditionHandler.when(validLanding)
.then(() -> {
boolean paid = robot.consumeEnergy(cost);
ConditionHandler.when(paid)
.then(() -> {
robot.moveTo(landX, landY);
getTile(landX, landY).onArrived(this, robot);
leapSuccess[0] = true;
})
.run();
})
.run();

return leapSuccess[0];
}

private void slideRecursively(Robot robot, int dx, int dy) {
int nextX = robot.getX() + dx;
int nextY = robot.getY() + dy;

boolean canSlide = isInside(nextX, nextY) && (!isCellOccupied(nextX, nextY));

ConditionHandler.when(canSlide)
.then(() -> {
Tile nextTile = getTile(nextX, nextY);
boolean isIce = (nextTile.getSymbol() == 'I');
ConditionHandler.when(isIce)
.then(() -> {
robot.moveTo(nextX, nextY);
slideRecursively(robot, dx, dy);
})
.run();
})
.run();
}

public void handleRampArrival(Robot robot) {
robot.deliverPackage();
boolean isDelivered = (robot.getStatus() == RobotStatus.TESLIM);
ConditionHandler.when(isDelivered)
.then(() -> deliveredCount++)
.run();
}

public int calculateTotalRemainingEnergy() {
return robots.stream().mapToInt(Robot::getEnergy).sum();
}
}
