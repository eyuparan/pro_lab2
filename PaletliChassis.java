public class PaletliChassis extends Chassis {
public PaletliChassis() {
super("PALETLI");
}

@Override
public StepResult interactWithSwamp(SwampTile tile) {
// Paletli robot bataklıkta zorlanmaz
return StepResult.normal(Constants.BATAKLIK_PALETLI_ENERJI);
}
}

