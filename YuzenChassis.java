public class YuzenChassis extends Chassis {
public YuzenChassis() {
super("YUZEN");
}

@Override
public StepResult interactWithLake(LakeTile tile) {
// Yüzen gövde gölü 1 enerjiyle geçer
return StepResult.normal(Constants.METAN_YUZEN_ENERJI);
}
}

