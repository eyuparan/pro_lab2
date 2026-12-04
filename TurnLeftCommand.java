public class TurnLeftCommand implements Command {
@Override
public void execute(SimulationWorld world, Robot robot) {
robot.turnLeft();
}
}
