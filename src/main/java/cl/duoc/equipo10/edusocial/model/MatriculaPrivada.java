package cl.duoc.equipo10.edusocial.model;

/**
 * Anotaciones --
 */
public class MatriculaPrivada extends Matricula  implements Certificable{

    public static final String TIPO = "Privada";
    public static final String[] JORNADAS = {"Mañana", "Tarde", "Completa"};
    private static final double ARANCEL_BASE = 250000;
    private static final double RECARGO_JORNADA_COMPLETA = 50000;
    private static final double RECARGO_CUOTA_ADICIONAL = 5000;

    private String jornada;
    private int cuotas;

    public MatriculaPrivada(String codigo, String nombreEstudiante, int edad, String nivel,
                            Apoderado apoderado, String jornada, int cuotas) {
        super(codigo, nombreEstudiante, edad, nivel, apoderado);
        setJornada(jornada);
        setCuotas(cuotas);
    }

    public String getJornada() {
        return jornada;
    }

    public void setJornada(String jornada) {
        boolean valida = false;
        for (String opcion : JORNADAS) {
            valida |= opcion.equals(jornada);
        }
        if (!valida) {
            throw new IllegalArgumentException("la jornada debe ser Mañana, Tarde o Completa");
        }
        this.jornada = jornada;
    }

    public int getCuotas() {
        return cuotas;
    }

    public void setCuotas(int cuotas) {
        if (cuotas < 1 || cuotas > 10) {
            throw new IllegalArgumentException("La cantidad de cuotas debe estar entre 1 y 10");
        }
        this.cuotas = cuotas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMatricula() {
        double costo = ARANCEL_BASE;
        if ("Completa".equals(jornada)) {
            costo += RECARGO_JORNADA_COMPLETA;
        }
        costo += (cuotas - 1) * RECARGO_CUOTA_ADICIONAL;
        return costo;
    }

    @Override
    public String generarComprobanteMatricula() {
        return cabeceraComprobante()
                + "Jornada: " + jornada + "\n"
                + "Cuotas de pago: " + cuotas + "\n"
                + "Arancel anual: " + formatearPesos(calcularCostoMatricula());
    }

}
