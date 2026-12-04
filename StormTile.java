public class StormTile extends Tile {
public StormTile() { super('T'); }

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithStorm(this);
}
}

