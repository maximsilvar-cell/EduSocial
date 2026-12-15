package cl.duoc.equipo10.edusocial.model;


import java.util.Locale;
import java.util.regex.Pattern;

/**
 * falta anotaciones
 */
public abstract class Matricula {
    public static final String[] ESTADOS = {"Postulada", "Verificada", "Matriculada", "Finalizada"};
    public static final String[] NIVELES = {"Básica", "Media"};

    private static final Pattern CODIGO_FORMATO = Pattern.compile("MAT-\\d{4}");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private int id;
    private final String codigo;
    private String nombreEstudiante;
    private int edad;
    private String nivel;
    private String estado;
    private Apoderado apoderado;

    protected Matricula(String codigo, String nombreEstudiante, int edad, String nivel, Apoderado apoderado) {
        if (codigo == null || !CODIGO_FORMATO.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException("el codigo debe tener el formato MAT-0000 (por ejemplo, MAT-1001)");
        }
        this.codigo = codigo.trim();
        setNombreEstudiante(nombreEstudiante);
        setEdad(edad);
        setNivel(nivel);
        setApoderado(apoderado);
        this.estado = ESTADOS[0];
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        if (nombreEstudiante == null || nombreEstudiante.isBlank()) {
            throw new IllegalArgumentException("El nombre del estudiante no puede estar vacío");
        }
        String limpio = nombreEstudiante.trim();
        if (limpio.length() < 3 || limpio.length() > 60) {
            throw new IllegalArgumentException("el nombre del estudiante debe tener entre 3 y 60 caracteres");
        }
        this.nombreEstudiante = limpio;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 5 || edad > 18) {
            throw new IllegalArgumentException("la edad del estudiante debe estar entre 5 y 18 años");
        }
        this.edad = edad;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null || !esValorDe(nivel, NIVELES)) {
            throw new IllegalArgumentException("El nivel educativo debe ser Básica o Media");
        }
        this.nivel = nivel;
    }

    public Apoderado getApoderado() {
        return apoderado;
    }

    public void setApoderado(Apoderado apoderado) {
        if (apoderado == null) {
            throw new IllegalArgumentException("La matrícula debe tener un apoderado");
        }
        this.apoderado = apoderado;
    }

    public String getEstado() {
        return estado;
    }

    public void restaurarEstado(String estado) {
        if (estado == null || !esValorDe(estado, ESTADOS)) {
            throw new IllegalArgumentException("Estado no valido: " + estado);
        }
        this.estado = estado;
    }

    public boolean isFinalizada() {
        return indiceEstado() == ESTADOS.length - 1;
    }

    public void avanzarEstado() {
        int indice = indiceEstado();
        if (indice == ESTADOS.length - 1) {
            throw new IllegalStateException("La matrícula " + codigo
                    + " ya esta Finalizada y no puede avanzar de estado");
        }
        this.estado = ESTADOS[indice + 1];
    }

    public abstract String getTipo();

    public abstract double calcularCostoMatricula();

    protected String cabeceraComprobante() {
        return "COMPROBANTE DE MATRÍCULA\n"
                + "Código: " + codigo + "\n"
                + "Estudiante: " + nombreEstudiante + " (" + edad + " años, " + nivel + ")\n"
                + "Apoderado: " + apoderado.getNombre() + " - RUT " + apoderado.getRut() + "\n"
                + "Modalidad: " + getTipo() + "\n"
                + "Estado: " + estado + "\n";
    }

    protected String formatearPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private int indiceEstado() {
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) {
                return i;
            }
        }
        throw new IllegalStateException("Estado desconocido: " + estado);
    }

    private static boolean esValorDe(String valor, String[] opciones) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

}
