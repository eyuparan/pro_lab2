public class StepResult {
private final boolean success; // Hücreye giriş/eylem başarılı mı?
private final int energyCost; // Harcanacak enerji miktarı
private final boolean cancelRemaining; // Komutun kalan adımları iptal edilecek mi? (Savrulma, geçememe vb.)
private final boolean isSlide; // Buzda kayma hareketi mi?
private final boolean isLeap; // Kayanın üstünden atlama hareketi mi?

public StepResult(boolean success, int energyCost, boolean cancelRemaining, boolean isSlide, boolean isLeap) {
this.success = success;
this.energyCost = energyCost;
this.cancelRemaining = cancelRemaining;
this.isSlide = isSlide;
this.isLeap = isLeap;
}

public static StepResult blocked() {
return new StepResult(false, 0, true, false, false);
}

public static StepResult normal(int cost) {
return new StepResult(true, cost, false, false, false);
}

public static StepResult stopHere(int cost) {
return new StepResult(true, cost, true, false, false);
}

public static StepResult slide(int cost) {
return new StepResult(true, cost, false, true, false);
}

public static StepResult leap(int cost) {
return new StepResult(true, cost, false, false, true);
}

public boolean isSuccess() {
return success;
}

public int getEnergyCost() {
return energyCost;
}

public boolean shouldCancelRemaining() {
return cancelRemaining;
}

public boolean isSlide() {
return isSlide;
}

public boolean isLeap() {
return isLeap;
}
}
