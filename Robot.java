public class Robot {
private final int id;
private final Chassis chassis;
private int x;
private int y;
private Direction direction;
private int energy;
private RobotStatus status;

public Robot(int id, Chassis chassis, int startX, int startY, int initialEnergy) {
this.id = id;
this.chassis = chassis;
this.x = startX;
this.y = startY;
this.direction = Direction.E;
this.energy = initialEnergy;
this.status = RobotStatus.AKTIF;
}

public int getId() { return id; }
public Chassis getChassis() { return chassis; }
public int getX() { return x; }
public int getY() { return y; }
public Direction getDirection() { return direction; }
public int getEnergy() { return energy; }
public RobotStatus getStatus() { return status; }

public boolean isActive() {
return this.status == RobotStatus.AKTIF;
}

public void turnRight() {
ConditionHandler.when(isActive())
.then(() -> this.direction = this.direction.turnRight())
.run();
}

public void turnLeft() {
ConditionHandler.when(isActive())
.then(() -> this.direction = this.direction.turnLeft())
.run();
}

public void moveTo(int newX, int newY) {
ConditionHandler.when(isActive())
.then(() -> {
this.x = newX;
this.y = newY;
})
.run();
}

public boolean consumeEnergy(int amount) {
boolean[] success = new boolean[]{false};

ConditionHandler.when(isActive())
.then(() -> {
boolean hasEnough = this.energy >= amount;
ConditionHandler.when(hasEnough)
.then(() -> {
this.energy -= amount;
success[0] = true;
})
.otherwise(() -> this.status = RobotStatus.ENERJISIZ)
.run();
})
.run();

return success[0];
}

public void deliverPackage() {
ConditionHandler.when(isActive())
.then(() -> {
boolean paid = consumeEnergy(Constants.TESLIM_ENERJI_MALIYETI);
ConditionHandler.when(paid)
.then(() -> this.status = RobotStatus.TESLIM)
.run();
})
.run();
}

public String getStatusReport() {
return String.format("ROBOT %d %s KONUM %d %d YON %s ENERJI %d DURUM %s",
id, chassis.getName(), x, y, direction.getSymbol(), energy, status.name());
}
}



