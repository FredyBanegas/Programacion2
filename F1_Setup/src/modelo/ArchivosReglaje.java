package modelo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

import modelo.Tuning.Feedback;
import modelo.Tuning.Parameter;
import modelo.Tuning.Setup;
import modelo.Tuning.Symptom;
import modelo.Tuning.Track;

public final class ArchivosReglaje {
    private static final String CABECERA_CSV = "circuito,parametro,valor";

    private ArchivosReglaje() {
    }

    public static final class PerfilGuardado implements Serializable, IValidable {
        private static final long serialVersionUID = 1L;

        private final Track circuito;
        // Los valores se guardan en el orden de Parameter.values().
        private final double[] valores;
        private final Symptom sensacion;
        private final int intensidad;
        private final String notas;
        private final boolean retroalimentacionRegistrada;

        public PerfilGuardado(Track track, Setup setup, Feedback feedback, boolean feedbackEntered) {
            circuito = Objects.requireNonNull(track);
            Parameter[] parametros = Parameter.values();
            valores = new double[parametros.length];
            for (Parameter parametro : parametros) {
                valores[parametro.ordinal()] = setup.value(parametro);
            }
            sensacion = feedback.symptom();
            intensidad = feedback.intensity();
            notas = feedback.notes();
            retroalimentacionRegistrada = feedbackEntered;
        }

        public Track track() {
            return circuito;
        }

        public Setup setup() {
            Parameter[] parametros = Parameter.values();
            if (valores == null || valores.length != parametros.length) {
                throw new IllegalArgumentException("Cantidad de parámetros incorrecta.");
            }
            EnumMap<Parameter, Double> reglaje = new EnumMap<>(Parameter.class);
            for (Parameter parametro : parametros) {
                double valor = valores[parametro.ordinal()];
                validarValor(parametro, valor);
                reglaje.put(parametro, valor);
            }
            return new Setup(reglaje);
        }

        public Feedback feedback() {
            if (sensacion == null || notas == null) {
                throw new IllegalArgumentException("La retroalimentación está incompleta.");
            }
            return new Feedback(sensacion, intensidad, notas);
        }

        public boolean feedbackEntered() {
            return retroalimentacionRegistrada;
        }

        @Override
        public void validar() {
            if (circuito == null) {
                throw new IllegalArgumentException("Falta el circuito del perfil.");
            }
            setup();
            feedback();
        }
    }

    public record ReglajeCsv(Track track, Setup setup) implements IExportable {
        @Override
        public List<List<String>> filasCsv() {
            List<List<String>> filas = new ArrayList<>();
            for (Parameter parametro : Parameter.values()) {
                filas.add(List.of(track.name(), parametro.name(), Double.toString(setup.value(parametro))));
            }
            return List.copyOf(filas);
        }
    }

    public static void guardarDat(File destino, List<PerfilGuardado> perfiles) throws IOException {
        ArrayList<PerfilGuardado> revisados = validarPerfiles(perfiles);
        Path archivo = destino.toPath().toAbsolutePath();
        Path temporal = Files.createTempFile(archivo.getParent(), "vertice-", ".tmp");
        try {
            try (FileOutputStream bytes = new FileOutputStream(temporal.toFile());
                 ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
                salida.writeObject(revisados);
            }
            reemplazarArchivo(temporal, archivo);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    public static List<PerfilGuardado> leerDat(File origen) throws IOException, ClassNotFoundException {
        try (FileInputStream bytes = new FileInputStream(origen);
             ObjectInputStream entrada = new EntradaPerfiles(bytes)) {
            // Solo se reconstruye el tipo de lista y los datos que usa esta aplicación.
            entrada.setObjectInputFilter(ArchivosReglaje::filtrarObjetos);
            Object datos = entrada.readObject();
            if (!(datos instanceof ArrayList<?> lista)) {
                throw new IOException("El archivo DAT no contiene una lista de perfiles.");
            }
            return validarPerfiles(lista);
        }
    }

    private static final class EntradaPerfiles extends ObjectInputStream {
        EntradaPerfiles(FileInputStream bytes) throws IOException {
            super(bytes);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass descriptor) throws IOException, ClassNotFoundException {
            // Los DAT de la versión anterior todavía contienen estos nombres de clase.
            return switch (descriptor.getName()) {
                case "vertice.ArchivosReglaje$PerfilGuardado" -> PerfilGuardado.class;
                case "vertice.Tuning$Track" -> Track.class;
                case "vertice.Tuning$Symptom" -> Symptom.class;
                default -> super.resolveClass(descriptor);
            };
        }
    }

    private static ObjectInputFilter.Status filtrarObjetos(ObjectInputFilter.FilterInfo info) {
        if (info.depth() > 8 || info.references() > 128) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> tipo = info.serialClass();
        if (tipo == null) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        if ((tipo == Object[].class && info.arrayLength() <= Track.values().length)
                || (tipo == double[].class && info.arrayLength() <= Parameter.values().length)
                || tipo == ArrayList.class || tipo == PerfilGuardado.class || tipo == Track.class
                || tipo == Symptom.class || tipo == Enum.class || tipo == String.class) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }

    private static ArrayList<PerfilGuardado> validarPerfiles(List<?> perfiles) throws IOException {
        if (perfiles.size() != Track.values().length) {
            throw new IOException("El archivo DAT debe contener un perfil por cada circuito.");
        }
        EnumSet<Track> circuitos = EnumSet.noneOf(Track.class);
        ArrayList<PerfilGuardado> revisados = new ArrayList<>();
        for (Object elemento : perfiles) {
            if (!(elemento instanceof PerfilGuardado perfil)) {
                throw new IOException("El archivo DAT contiene un perfil incorrecto.");
            }
            try {
                perfil.validar();
            } catch (IllegalArgumentException ex) {
                throw new IOException("El archivo DAT contiene un perfil inválido. " + ex.getMessage(), ex);
            }
            if (!circuitos.add(perfil.track())) {
                throw new IOException("El archivo DAT repite el circuito " + perfil.track().label() + ".");
            }
            revisados.add(perfil);
        }
        return revisados;
    }

    public static void escribirCsv(File destino, Track pista, Setup reglaje) throws IOException {
        Path archivo = destino.toPath().toAbsolutePath();
        Path temporal = Files.createTempFile(archivo.getParent(), "vertice-", ".tmp");
        try {
            try (BufferedWriter salida = new BufferedWriter(new FileWriter(temporal.toFile(), StandardCharsets.UTF_8))) {
                salida.write(CABECERA_CSV);
                salida.newLine();
                escribirFilasCsv(salida, new ReglajeCsv(pista, reglaje));
            }
            reemplazarArchivo(temporal, archivo);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    public static ReglajeCsv leerCsv(File origen) throws IOException {
        try (BufferedReader entrada = new BufferedReader(new FileReader(origen, StandardCharsets.UTF_8))) {
            String cabecera = entrada.readLine();
            if (cabecera != null && cabecera.startsWith("\uFEFF")) {
                cabecera = cabecera.substring(1);
            }
            if (!CABECERA_CSV.equals(cabecera)) {
                throw new IOException("La primera línea debe decir " + CABECERA_CSV + ".");
            }

            Track circuito = null;
            EnumMap<Parameter, Double> valores = new EnumMap<>(Parameter.class);
            int numeroLinea = 1;
            String linea;
            while ((linea = entrada.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank()) {
                    continue;
                }
                String[] campos = linea.split(",", -1);
                if (campos.length != 3) {
                    throw errorCsv(numeroLinea, "Se esperaban tres columnas.");
                }

                Track pista;
                Parameter parametro;
                double valor;
                try {
                    pista = Track.valueOf(campos[0].strip());
                    parametro = Parameter.valueOf(campos[1].strip());
                    valor = Double.parseDouble(campos[2].strip());
                } catch (IllegalArgumentException ex) {
                    throw errorCsv(numeroLinea, "Revisa el identificador del circuito, el parámetro y el número.");
                }
                if (circuito == null) {
                    circuito = pista;
                } else if (circuito != pista) {
                    throw errorCsv(numeroLinea, "Todas las filas deben pertenecer al mismo circuito.");
                }
                if (valores.containsKey(parametro)) {
                    throw errorCsv(numeroLinea, "El parámetro " + parametro.name() + " está repetido.");
                }
                try {
                    validarValor(parametro, valor);
                } catch (IllegalArgumentException ex) {
                    throw errorCsv(numeroLinea, ex.getMessage());
                }
                valores.put(parametro, valor);
            }

            if (valores.size() != Parameter.values().length) {
                throw new IOException("Faltan parámetros. El archivo debe incluir todos los valores del reglaje.");
            }
            return new ReglajeCsv(circuito, new Setup(valores));
        }
    }

    private static void validarValor(Parameter parametro, double valor) {
        if (!Double.isFinite(valor) || valor < parametro.min() || valor > parametro.max()
                || valor != parametro.normalize(valor)) {
            throw new IllegalArgumentException("Valor fuera del rango o paso de «" + parametro.label() + "».");
        }
    }

    private static IOException errorCsv(int numeroLinea, String detalle) {
        return new IOException("Línea " + numeroLinea + ". " + detalle);
    }

    static void escribirFilasCsv(BufferedWriter salida, IExportable datos) throws IOException {
        for (List<String> fila : datos.filasCsv()) {
            StringJoiner linea = new StringJoiner(",");
            for (String celda : fila) {
                String valor = celda;
                if (celda.indexOf(',') >= 0 || celda.indexOf('"') >= 0
                        || celda.indexOf('\n') >= 0 || celda.indexOf('\r') >= 0) {
                    valor = "\"" + celda.replace("\"", "\"\"") + "\"";
                }
                linea.add(valor);
            }
            salida.write(linea.toString());
            salida.newLine();
        }
    }

    static void reemplazarArchivo(Path temporal, Path destino) throws IOException {
        try {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
