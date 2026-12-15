package cl.duoc.equipo10.edusocial.model;

public class MatriculaPublica extends Matricula implements Certificable{

    public static final String TIPO = "Pública";
    private static final double MATERIALES = 15000;
    private static final double TRANSPORTE_POR_KM = 1000;
    private static final int KM_LIBRES = 10;

    private boolean becaAlimentacion;
    private double distancia;

    public MatriculaPublica(String codigo, String nombreEstudiante, int edad, String nivel,
                            Apoderado apoderado, boolean becaAlimentacion, double distancia) {
        super(codigo, nombreEstudiante, edad, nivel, apoderado);
        this.becaAlimentacion = becaAlimentacion;
        setDistancia(distancia);
    }

    public boolean isBecaAlimentacion() {
        return becaAlimentacion;
    }

    public void setBecaAlimentacion(boolean becaAlimentacion) {
        this.becaAlimentacion = becaAlimentacion;
    }

    public double getDistancia() {
        return distancia;
    }

    public void setDistancia(double distancia) {
        if (distancia < 0.1 || distancia > 50.0) {
            throw new IllegalArgumentException("La distancia debe estar entre 0,1 y 50,0 km");
        }
        this.distancia = distancia;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMatricula() {
        double costo = becaAlimentacion ? 0 : MATERIALES;
        int kmCompletos = (int) Math.floor(distancia);
        if (kmCompletos > KM_LIBRES) {
            costo += (kmCompletos - KM_LIBRES) * TRANSPORTE_POR_KM;
        }
        return costo;
    }
    @Override
    public String generarComprobanteMatricula() {
        return cabeceraComprobante()
                + "Beca de alimentacion: " + (becaAlimentacion ? "Sí" : "No") + "\n"
                + "Distancia al establecimiento: " + String.format("%.1f", distancia) + " km\n"
                + "Arancel anual: " + formatearPesos(calcularCostoMatricula());
    }

}
