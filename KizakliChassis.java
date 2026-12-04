public class KizakliChassis extends Chassis {
public KizakliChassis() {
super("KIZAKLI");
}

@Override
public StepResult interactWithIce(IceTile tile) {
// Kızaklı robot buzda sonuna kadar kayar
return StepResult.slide(Constants.BUZ_KIZAKLI_ENERJI);
}
}

