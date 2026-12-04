public class SwampTile extends Tile {
public SwampTile() { super('B'); }

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithSwamp(this);
}
}
