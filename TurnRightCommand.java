public class TurnRightCommand implements Command {
@Override
public void execute(SimulationWorld world, Robot robot) {
robot.turnRight();
}
}

