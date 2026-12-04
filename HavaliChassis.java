public class HavaliChassis extends Chassis {
public HavaliChassis() {
super("HAVALI");
}

@Override
public StepResult interactWithStorm(StormTile tile) {
// Havalı robot toz fırtınasında savrulur ve kalır
return StepResult.stopHere(Constants.TOZ_FIRTINASI_HAVALI_ENERJI);
}

@Override
public StepResult interactWithRock(RockTile tile) {
return StepResult.normal(Constants.KAYA_HAVALI_ENERJI);
}

@Override
public StepResult interactWithLake(LakeTile tile) {
return StepResult.normal(Constants.METAN_HAVALI_ENERJI);
}

@Override
public StepResult interactWithIce(IceTile tile) {
return StepResult.normal(Constants.BUZ_HAVALI_ENERJI);
}

@Override
public StepResult interactWithSwamp(SwampTile tile) {
return StepResult.normal(Constants.DUZ_ZEMIN_ENERJI);
}
}
