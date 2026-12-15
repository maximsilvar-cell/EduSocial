package cl.duoc.equipo10.edusocial.model;

import java.util.Locale;
import java.util.regex.Pattern;


/**
 *  Apoderado responsable de las matriculas
 *  El rut se guarda normalizado (sin puntos, con guion y digito verificador)
 */
public class Apoderado {


    // formatos esperados en el telefono y rut
    private static final Pattern RUT_FORMATO = Pattern.compile("\\d{7,8}-[\\dK]");
    private static final Pattern TELEFONO_FORMATO = Pattern.compile("\\d{9}");
    //--------------------------------------------------------------------------------


    // rut del apoderado, nombre y telefono
    private final String rut;
    private String nombre;
    private String telefono;
    //---------------------------------------------------

    /**
     * Crea un nuevo apoderado validando sus datos
     *
     * @param rut rut se normaliza y se valida con su digito verificador
     * @param nombre nombre completo, entre 3 y 80 letras
     * @param telefono telefono de 9 digitos
     */
    public Apoderado(String rut, String nombre, String telefono) {
        this.rut = normalizarRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del apoderado no puede estar vacío.");
        }
        String limpio = nombre.trim();
        if (limpio.length() < 3 || limpio.length() > 80) {
            throw new IllegalArgumentException("El nombre del apoderado debe tener entre 3 y 80 caracteres.");
        }
        this.nombre = limpio;
    }


    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !TELEFONO_FORMATO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono del apoderado debe tener 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public static String normalizarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del apoderado es obligatorio.");
        }
        String limpio = rut.replaceAll("[\\s.]", "").toUpperCase(Locale.ROOT);
        if (!RUT_FORMATO.matcher(limpio).matches() || !digitoVerificadorValido(limpio)) {
            throw new IllegalArgumentException("El RUT no es válido. Use el formato 12345678-5.");
        }
        return limpio;
    }

    private static boolean digitoVerificadorValido(String rut) {
        String[] partes = rut.split("-");
        String cuerpo = partes[0];
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        String dvEsperado = resto == 11 ? "0" : resto == 10 ? "K" : String.valueOf(resto);
        return partes[1].equals(dvEsperado);
    }

}
