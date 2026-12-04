public class MoveForwardCommand implements Command {
private final int steps;

public MoveForwardCommand(int steps) {
this.steps = steps;
}

public int getSteps() {
return steps;
}

@Override
public void execute(SimulationWorld world, Robot robot) {
world.executeMoveForward(robot, steps);
}
}
