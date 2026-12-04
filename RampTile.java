public class RampTile extends Tile {
public RampTile() {
super('H');
}

@Override
public StepResult evaluateEntry(Chassis chassis) {
// Rampaya adım atmanın kendi maliyeti 0'dır; teslim işlemi sırasında 1 enerji düşer
return StepResult.normal(0);
}

@Override
public void onArrived(SimulationWorld world, Robot robot) {
world.handleRampArrival(robot);
}
}

