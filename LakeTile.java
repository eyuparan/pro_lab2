public class LakeTile extends Tile {
public LakeTile() { super('~'); }

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithLake(this);
}

@Override
public boolean isStandable() {
return false;
}
}

