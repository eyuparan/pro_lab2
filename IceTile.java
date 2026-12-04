public class IceTile extends Tile {
public IceTile() {
super('I');
}

@Override
public StepResult evaluateEntry(Chassis chassis) {
return chassis.interactWithIce(this);
}
}

