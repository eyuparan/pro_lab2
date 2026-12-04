public class PlainTile extends Tile {
public PlainTile() { super('.'); }

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithPlain(this);
}
}
