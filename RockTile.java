public class RockTile extends Tile {
public RockTile() { super('K'); }

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithRock(this);
}

@Override
public boolean isStandable() {
return false;
}
}


