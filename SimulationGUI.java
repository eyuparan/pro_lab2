import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class SimulationGUI extends JFrame {
private final SimulationWorld world;
private final List<Runnable> microSteps = new ArrayList<>();
private int currentStepIndex = 0;

private final GridPanel gridPanel;
private final JLabel statusLabel;
private final JButton nextButton;
private final JButton autoButton;
private final Timer playTimer;
private boolean isPlaying = false;

private static final Map<Character, Color> TILE_COLORS = new HashMap<>();
private static final Map<Character, String> TILE_NAMES = new HashMap<>();

static {
TILE_COLORS.put('.', new Color(248, 249, 250)); // Düz Zemin
TILE_COLORS.put('T', new Color(254, 243, 199)); // Toz Fırtınası
TILE_COLORS.put('K', new Color(156, 163, 175)); // Kaya
TILE_COLORS.put('~', new Color(186, 230, 253)); // Göl
TILE_COLORS.put('I', new Color(207, 250, 254)); // Buz
TILE_COLORS.put('X', new Color(75, 85, 99)); // Engel
TILE_COLORS.put('H', new Color(187, 247, 208)); // Teslim Rampası
TILE_COLORS.put('B', new Color(217, 180, 142)); // Bataklık

TILE_NAMES.put('.', "DÜZ");
TILE_NAMES.put('T', "FIRTINA");
TILE_NAMES.put('K', "KAYA");
TILE_NAMES.put('~', "GÖL");
TILE_NAMES.put('I', "BUZ");
TILE_NAMES.put('X', "ENGEL");
TILE_NAMES.put('H', "RAMPA");
TILE_NAMES.put('B', "BATAKLIK");
}

public SimulationGUI(SimulationWorld world, List<Command> commands) {
this.world = world;

// Komutları robot robot ve kare kare mikro adımlara bölüyoruz
buildMicroSteps(commands);

setTitle("Robot Simülasyonu - Adım Adım Canlandırma");
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
setLayout(new BorderLayout(10, 10));
getContentPane().setBackground(new Color(241, 245, 249));

this.gridPanel = new GridPanel();
add(gridPanel, BorderLayout.CENTER);

JPanel bottomContainer = new JPanel(new BorderLayout(10, 10));
bottomContainer.setBackground(new Color(241, 245, 249));
bottomContainer.setBorder(BorderFactory.createEmptyBorder(8, 14, 12, 14));

statusLabel = new JLabel("Hazır | Toplam Mikro Adım: " + microSteps.size() + " | Kalan Enerji: " + world.calculateTotalRemainingEnergy());
statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
statusLabel.setForeground(new Color(30, 41, 59));
bottomContainer.add(statusLabel, BorderLayout.NORTH);

JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
buttonPanel.setOpaque(false);

nextButton = new JButton("1 Kare İlerlet");
nextButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
nextButton.setFocusPainted(false);

autoButton = new JButton("Otomatik Oynat");
autoButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
autoButton.setFocusPainted(false);

nextButton.addActionListener(e -> stepOnce());

// Otomatik oynatmada akıcı animasyon hızı (180 ms)
playTimer = new Timer(180, e -> {
boolean hasMore = currentStepIndex < microSteps.size();
ConditionHandler.when(hasMore)
.then(this::stepOnce)
.otherwise(this::stopAutoPlay)
.run();
});

autoButton.addActionListener(e -> toggleAutoPlay());

buttonPanel.add(nextButton);
buttonPanel.add(autoButton);
bottomContainer.add(buttonPanel, BorderLayout.SOUTH);

add(bottomContainer, BorderLayout.SOUTH);

pack();
setLocationRelativeTo(null);
setVisible(true);
}

private void buildMicroSteps(List<Command> commands) {
commands.forEach(cmd -> {
boolean isMove = cmd instanceof MoveForwardCommand;
ConditionHandler.when(isMove)
.then(() -> {
MoveForwardCommand mfc = (MoveForwardCommand) cmd;
world.getRobots().forEach(robot -> {
IntStream.range(0, mfc.getSteps()).forEach(i -> {
microSteps.add(() -> world.executeMoveForward(robot, 1));
});
});
})
.otherwise(() -> {
world.getRobots().forEach(robot -> {
microSteps.add(() -> cmd.execute(world, robot));
});
})
.run();
});
}

private void toggleAutoPlay() {
isPlaying = !isPlaying;
ConditionHandler.when(isPlaying)
.then(() -> {
autoButton.setText("Durdur");
nextButton.setEnabled(false);
playTimer.start();
})
.otherwise(this::stopAutoPlay)
.run();
}

private void stopAutoPlay() {
isPlaying = false;
autoButton.setText("Otomatik Oynat");
nextButton.setEnabled(true);
playTimer.stop();
}

private void stepOnce() {
boolean canStep = currentStepIndex < microSteps.size();
ConditionHandler.when(canStep).then(() -> {
microSteps.get(currentStepIndex).run();
currentStepIndex++;

statusLabel.setText(String.format("Adım: %d / %d | Teslim: %d | Kalan Enerji: %d",
currentStepIndex, microSteps.size(), world.getDeliveredCount(), world.calculateTotalRemainingEnergy()));
gridPanel.repaint();
}).run();
}

private class GridPanel extends JPanel {
private static final int CELL_SIZE = 64;

public GridPanel() {
setPreferredSize(new Dimension(world.getWidth() * CELL_SIZE, world.getHeight() * CELL_SIZE));
setBackground(Color.WHITE);
}

@Override
protected void paintComponent(Graphics g) {
super.paintComponent(g);
Graphics2D g2 = (Graphics2D) g;
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

// 1. Zeminleri Çiz
IntStream.range(0, world.getHeight()).forEach(r -> {
IntStream.range(0, world.getWidth()).forEach(c -> {
Tile tile = world.getTile(c, r);
char sym = tile.getSymbol();
Color bg = TILE_COLORS.getOrDefault(sym, Color.WHITE);

int px = c * CELL_SIZE;
int py = r * CELL_SIZE;

g2.setColor(bg);
g2.fillRect(px, py, CELL_SIZE, CELL_SIZE);

g2.setColor(new Color(226, 232, 240));
g2.drawRect(px, py, CELL_SIZE, CELL_SIZE);

g2.setColor(new Color(100, 116, 139, 120));
g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
g2.drawString(TILE_NAMES.getOrDefault(sym, String.valueOf(sym)), px + 4, py + 13);
});
});

// 2. Robotları Çiz
world.getRobots().forEach(robot -> {
int px = robot.getX() * CELL_SIZE;
int py = robot.getY() * CELL_SIZE;

boolean delivered = (robot.getStatus() == RobotStatus.TESLIM);
Color bodyColor = delivered ? new Color(16, 185, 129) : new Color(37, 99, 235);

g2.setColor(bodyColor);
g2.fillRoundRect(px + 6, py + 14, CELL_SIZE - 12, CELL_SIZE - 20, 10, 10);

g2.setColor(bodyColor.darker());
g2.setStroke(new BasicStroke(1.5f));
g2.drawRoundRect(px + 6, py + 14, CELL_SIZE - 12, CELL_SIZE - 20, 10, 10);

g2.setColor(Color.WHITE);
g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
String rText = "R" + robot.getId() + " (" + robot.getDirection().getSymbol() + ")";
FontMetrics fm = g2.getFontMetrics();
g2.drawString(rText, px + (CELL_SIZE - fm.stringWidth(rText)) / 2, py + 30);

g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
String subText = delivered ? "TESLİM" : "E: " + robot.getEnergy();
FontMetrics fm2 = g2.getFontMetrics();
g2.drawString(subText, px + (CELL_SIZE - fm2.stringWidth(subText)) / 2, py + 44);
});
}
}
}
