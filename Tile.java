public abstract class Tile {
private final char symbol;

public Tile(char symbol) {
this.symbol = symbol;
}

public char getSymbol() {
return symbol;
}

public abstract StepResult evaluateEntry(Chassis chassis);

public boolean isStandable() {
return true;
}

public void onArrived(SimulationWorld world, Robot robot) {
// Varsayılan boş
}
}


