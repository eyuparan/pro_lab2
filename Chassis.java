public abstract class Chassis {
private final String name;

public Chassis(String name) {
this.name = name;
}

public String getName() {
return name;
}

// Her zemin için varsayılan (default) davranışlar:
public StepResult interactWithPlain(PlainTile tile) {
return StepResult.normal(Constants.DUZ_ZEMIN_ENERJI);
}

public StepResult interactWithStorm(StormTile tile) {
return StepResult.normal(Constants.TOZ_FIRTINASI_GENEL_ENERJI);
}

public StepResult interactWithRock(RockTile tile) {
return StepResult.normal(Constants.KAYA_GENEL_ENERJI);
}

public StepResult interactWithLake(LakeTile tile) {
return StepResult.blocked(); // Varsayılan olarak robotlar göle giremez
}

public StepResult interactWithIce(IceTile tile) {
return StepResult.normal(Constants.BUZ_GENEL_ENERJI);
}

public StepResult interactWithObstacle(ObstacleTile tile) {
return StepResult.blocked();
}

public StepResult interactWithRamp(RampTile tile) {
return StepResult.normal(Constants.TESLIM_ENERJI_MALIYETI);
}

public StepResult interactWithSwamp(SwampTile tile) {
return StepResult.normal(Constants.BATAKLIK_GENEL_ENERJI);
}
}


