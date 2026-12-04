public class ObstacleTile extends Tile {
public ObstacleTile() { super('X'); }

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithObstacle(this);
}

@Override
public boolean isStandable() {
return false;
}
}
