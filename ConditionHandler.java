import java.util.HashMap;
import java.util.Map;

public class ConditionHandler {
private final boolean condition;
private final Map<Boolean, Runnable> actions = new HashMap<>();

public ConditionHandler(boolean condition) {
this.condition = condition;
}

public static ConditionHandler when(boolean condition) {
return new ConditionHandler(condition);
}

public ConditionHandler then(Runnable action) {
actions.put(true, action);
return this;
}

public ConditionHandler otherwise(Runnable action) {
actions.put(false, action);
return this;
}

public void run() {
actions.getOrDefault(condition, () -> {}).run();
}
}
