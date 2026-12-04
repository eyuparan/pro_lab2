public enum Direction {
E(1, 0, "E"), // Doğu (Sağ)
S(0, 1, "S"), // Güney (Aşağı)
W(-1, 0, "W"), // Batı (Sol)
N(0, -1, "N"); // Kuzey (Yukarı)

private final int dx;
private final int dy;
private final String symbol;

Direction(int dx, int dy, String symbol) {
this.dx = dx;
this.dy = dy;
this.symbol = symbol;
}

public int getDx() {
return dx;
}

public int getDy() {
return dy;
}

public String getSymbol() {
return symbol;
}

public Direction turnRight() {
switch (this) {
case E: return S;
case S: return W;
case W: return N;
case N: return E;
default: return this;
}
}

public Direction turnLeft() {
switch (this) {
case E: return N;
case N: return W;
case W: return S;
case S: return E;
default: return this;
}
}
}

