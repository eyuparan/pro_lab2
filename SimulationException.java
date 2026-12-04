public class SimulationException extends Exception {
private final String dosyaAdi;
private final int satirNo;

public SimulationException(String dosyaAdi, int satirNo, String sebep) {
super("HATA [" + dosyaAdi + " Satir " + satirNo + "]: " + sebep);
this.dosyaAdi = dosyaAdi;
this.satirNo = satirNo;
}

public String getDosyaAdi() {
return dosyaAdi;
}

public int getSatirNo() {
return satirNo;
}
}
