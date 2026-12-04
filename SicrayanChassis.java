public class SicrayanChassis extends Chassis {
public SicrayanChassis() {
super("SICRAYAN");
}

@Override
public StepResult interactWithRock(RockTile tile) {
// Sıçrayan robot kayanın üzerinden arkadaki hücreye atlar
return StepResult.leap(Constants.KAYA_SICRAYAN_ENERJI);
}
}

