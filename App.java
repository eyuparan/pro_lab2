import javax.swing.SwingUtilities;
import java.util.List;

public class App {
public static void main(String[] args) {
String mapFile = "harita.txt";
String commandFile = "komutlar.txt";

try {
// Görsel arayüz için temiz dünya ve komutlar
SimulationWorld guiWorld = FileParser.loadMap(mapFile);
List<Command> guiCommands = FileParser.loadCommands(commandFile);

// Konsol çıktısı için bağımsız dünya
SimulationWorld consoleWorld = FileParser.loadMap(mapFile);
List<Command> consoleCommands = FileParser.loadCommands(commandFile);

consoleCommands.forEach(cmd -> consoleWorld.getRobots().forEach(robot -> cmd.execute(consoleWorld, robot)));
consoleWorld.getRobots().forEach(robot -> System.out.println(robot.getStatusReport()));
System.out.println("TESLIM " + consoleWorld.getDeliveredCount());
System.out.println("KALAN_ENERJI " + consoleWorld.calculateTotalRemainingEnergy());

// Arayüz penceresini başlat
SwingUtilities.invokeLater(() -> new SimulationGUI(guiWorld, guiCommands));

} catch (SimulationException e) {
System.err.println(e.getMessage());
} catch (Exception e) {
System.err.println("Hata: " + e.getMessage());
}
}
}
