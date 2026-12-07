/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Roy
 */
public final class AjusteF1 {

    private static final List<ReglaAjuste> REGLAS = List.of(
            new ReglaAerodinamica(), new ReglaCamber(), new ReglaPresionLlantas(),
            new ReglaDiferencial(), new ReglaFrenos());

    private AjusteF1() {
    }

    public enum Track {
        SPA("Spa-Francorchamps", "Spa",
                List.of("Recta de Kemmel", "Subida de Raidillon", "Sector medio rápido"),
                "La recta de Kemmel premia la velocidad punta. La compresión de Eau Rouge, la subida de "
                + "Raidillon y el sector medio exigen apoyo en curvas rápidas.",
                "Usa carga media-baja para equilibrar la velocidad en recta con la estabilidad en el sector medio."),
        MONZA("Monza", "Monza",
                List.of("Rectas largas", "Desnivel leve", "Frenadas de chicana"),
                "Las rectas dominan la vuelta y el desnivel es leve. Las chicanas de Rettifilo y Roggia "
                + "exigen frenadas intensas desde alta velocidad.",
                "Usa poca ala para ganar velocidad punta y comprueba el reparto de frenada en las chicanas."),
        MONACO("Mónaco", "Mónaco",
                List.of("Rectas cortas", "Subida a Casino", "Horquilla lenta"),
                "El trazado urbano sube de Sainte-Dévote al Casino y baja hacia Mirabeau. La horquilla y "
                + "las curvas lentas interrumpen casi toda la vuelta.",
                "Prioriza la carga alta y una entrega suave de potencia al salir de las curvas lentas."),
        BARCELONA("Barcelona-Catalunya", "Barcelona",
                List.of("Recta principal larga", "Subida a Campsa", "Chicana final de 2022"),
                "Combina una recta principal larga, la subida hacia Campsa, curvas de apoyo prolongado "
                + "y la chicana del último sector del trazado de 2022.",
                "Usa carga media-alta para sostener el coche en curvas largas y vigila la temperatura de las llantas."),
        SUZUKA("Suzuka", "Suzuka",
                List.of("Recta hacia 130R", "Desnivel en las eses", "Cambios de dirección"),
                "Las eses y Dunlop enlazan cambios de dirección con una subida. Spoon desemboca en "
                + "la recta posterior y la curva rápida 130R.",
                "Usa carga media-alta para dar apoyo en las eses y conserva estabilidad trasera en 130R.");

        private final String label;
        private final String shortName;
        private final List<String> characteristics;
        private final String profile;
        private final String strategy;

        Track(String label, String shortName, List<String> characteristics, String profile, String strategy) {
            this.label = label;
            this.shortName = shortName;
            this.characteristics = characteristics;
            this.profile = profile;
            this.strategy = strategy;
        }

        public String label() {
            return label;
        }

        public String shortName() {
            return shortName;
        }

        public List<String> characteristics() {
            return characteristics;
        }

        public String profile() {
            return profile;
        }

        public String strategy() {
            return strategy;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public enum Area {
        AERO("Aerodinámica", "Los alerones delantero y trasero generan carga. Un valor mayor da más apoyo en curva y aumenta la resistencia en recta."),
        CAMBER("Camber", "La caída es la inclinación de las ruedas vistas de frente. Con caída negativa, la parte superior se inclina hacia el monoplaza."),
        TYRES("Llantas", "La presión se regula por separado en las cuatro llantas. Influye en su respuesta y temperatura durante una tanda."),
        DIFFERENTIAL("Diferencial", "El diferencial del eje trasero regula cuánto pueden girar sus ruedas a distinta velocidad, al acelerar o al soltar el acelerador."),
        BRAKES("Frenos", "La presión determina la fuerza máxima de frenado. El reparto delantero indica qué porcentaje se aplica al eje delantero.");

        private final String label;
        private final String description;

        Area(String label, String description) {
            this.label = label;
            this.description = description;
        }

        public String label() {
            return label;
        }

        public String description() {
            return description;
        }
    }

    public enum Parameter {
        FRONT_WING(Area.AERO, "Alerón delantero", "", 0, 50, 1, 0),
        REAR_WING(Area.AERO, "Alerón trasero", "", 0, 50, 1, 0),
        FRONT_CAMBER(Area.CAMBER, "Caída delantera", "°", -3.50, -2.50, 0.10, 2),
        REAR_CAMBER(Area.CAMBER, "Caída trasera", "°", -2.00, -1.00, 0.10, 2),
        FRONT_LEFT_PRESSURE(Area.TYRES, "Delantera izquierda", "psi", 21.0, 25.0, 0.25, 1),
        FRONT_RIGHT_PRESSURE(Area.TYRES, "Delantera derecha", "psi", 21.0, 25.0, 0.25, 1),
        REAR_LEFT_PRESSURE(Area.TYRES, "Trasera izquierda", "psi", 19.5, 23.5, 0.25, 1),
        REAR_RIGHT_PRESSURE(Area.TYRES, "Trasera derecha", "psi", 19.5, 23.5, 0.25, 1),
        ON_THROTTLE(Area.DIFFERENTIAL, "Al acelerar", "%", 50, 100, 1, 0),
        OFF_THROTTLE(Area.DIFFERENTIAL, "Sin acelerar", "%", 50, 100, 1, 0),
        BRAKE_PRESSURE(Area.BRAKES, "Presión de frenado", "%", 50, 100, 1, 0),
        FRONT_BRAKE_BIAS(Area.BRAKES, "Reparto de frenada delantero", "%", 50, 70, 1, 0);

        private final Area area;
        private final String label;
        private final String unit;
        private final double min;
        private final double max;
        private final double step;
        private final int displayDecimals;

        Parameter(Area area, String label, String unit, double min, double max, double step, int displayDecimals) {
            this.area = area;
            this.label = label;
            this.unit = unit;
            this.min = min;
            this.max = max;
            this.step = step;
            this.displayDecimals = displayDecimals;
        }

        public Area area() {
            return area;
        }

        public String label() {
            return label;
        }

        public String unit() {
            return unit;
        }

        public double min() {
            return min;
        }

        public double max() {
            return max;
        }

        public double step() {
            return step;
        }

        /**
         * Limita el valor y lo alinea con las posiciones del selector.
         */
        public double normalize(double value) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("El valor debe ser un número finito.");
            }
            double bounded = Math.max(min, Math.min(max, value));
            long ticks = Math.round((bounded - min) / step);
            return Math.round((min + ticks * step) * 100.0) / 100.0;
        }

        public String format(double value) {
            String number = String.format(Locale.ROOT, "%." + displayDecimals + "f", value);
            return number + (unit.equals("psi") ? " psi" : unit);
        }
    }

    public enum Symptom {
        UNDERSTEER_ENTRY("Subviraje al entrar en curva"),
        UNDERSTEER_FAST("Subviraje en curvas rápidas"),
        OVERSTEER_ENTRY("Sobreviraje al entrar en curva"),
        OVERSTEER_FAST("Sobreviraje en curvas rápidas"),
        WHEELSPIN_EXIT("Patinaje al acelerar a la salida"),
        FRONT_TYRES_HOT("Llantas delanteras muy calientes"),
        REAR_TYRES_HOT("Llantas traseras muy calientes"),
        FRONT_INSIDE_HOT("Borde interior delantero muy caliente"),
        REAR_INSIDE_HOT("Borde interior trasero muy caliente"),
        FRONT_LOCKUP("Bloqueo de frenos delanteros"),
        REAR_LOCKUP("Bloqueo de frenos traseros"),
        LOW_STRAIGHT_SPEED("Poca velocidad en recta"),
        BALANCED("Sin problemas");

        private final String label;

        Symptom(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public record Feedback(Symptom symptom, int intensity, String notes) {

        public Feedback {
            Objects.requireNonNull(symptom, "Selecciona una sensación.");
            if (intensity < 1 || intensity > 3) {
                throw new IllegalArgumentException("La intensidad debe estar entre 1 y 3.");
            }
            notes = notes == null ? "" : notes.strip();
        }
    }

    public record Setup(Map<Parameter, Double> values) {

        public Setup {
            Objects.requireNonNull(values, "Se requieren valores de configuración.");
            EnumMap<Parameter, Double> validated = new EnumMap<>(Parameter.class);
            for (Parameter parameter : Parameter.values()) {
                Double value = values.get(parameter);
                if (value == null) {
                    throw new IllegalArgumentException("Falta un valor para «" + parameter.label() + "».");
                }
                validated.put(parameter, parameter.normalize(value));
            }
            values = Map.copyOf(validated);
        }

        public double value(Parameter parameter) {
            return values.get(parameter);
        }

        public Setup with(Parameter parameter, double value) {
            EnumMap<Parameter, Double> updated = new EnumMap<>(values);
            updated.put(parameter, value);
            return new Setup(updated);
        }

        private Setup adjust(int ticks, Parameter... parameters) {
            EnumMap<Parameter, Double> updated = new EnumMap<>(values);
            for (Parameter parameter : parameters) {
                updated.put(parameter, value(parameter) + ticks * parameter.step());
            }
            return new Setup(updated);
        }
    }

    public record Recommendation(Setup setup, String explanation) {

    }

    /**
     * Valores iniciales orientativos para una tanda de práctica en seco.
     */
    public static Setup baseline(Track track) {
        return switch (track) {
            case SPA ->
                setup(18, 22, -2.80, -1.30, 22.50, 21.00, 60, 54, 100, 54);
            case MONZA ->
                setup(8, 12, -2.60, -1.10, 23.00, 21.50, 62, 55, 100, 54);
            case MONACO ->
                setup(46, 49, -2.70, -1.20, 22.50, 20.50, 55, 53, 96, 53);
            case BARCELONA ->
                setup(32, 37, -2.90, -1.40, 22.00, 20.50, 58, 54, 98, 54);
            case SUZUKA ->
                setup(31, 36, -2.90, -1.40, 22.00, 20.75, 59, 55, 98, 54);
        };
    }

    private static Setup setup(int frontWing, int rearWing, double frontCamber, double rearCamber,
            double frontTyres, double rearTyres, int onThrottle, int offThrottle,
            int brakePressure, int brakeBias) {
        return new Setup(Map.ofEntries(
                Map.entry(Parameter.FRONT_WING, (double) frontWing),
                Map.entry(Parameter.REAR_WING, (double) rearWing),
                Map.entry(Parameter.FRONT_CAMBER, frontCamber),
                Map.entry(Parameter.REAR_CAMBER, rearCamber),
                Map.entry(Parameter.FRONT_LEFT_PRESSURE, frontTyres),
                Map.entry(Parameter.FRONT_RIGHT_PRESSURE, frontTyres),
                Map.entry(Parameter.REAR_LEFT_PRESSURE, rearTyres),
                Map.entry(Parameter.REAR_RIGHT_PRESSURE, rearTyres),
                Map.entry(Parameter.ON_THROTTLE, (double) onThrottle),
                Map.entry(Parameter.OFF_THROTTLE, (double) offThrottle),
                Map.entry(Parameter.BRAKE_PRESSURE, (double) brakePressure),
                Map.entry(Parameter.FRONT_BRAKE_BIAS, (double) brakeBias)));
    }

    public static Recommendation recommend(Track track, Setup current, Feedback feedback) {
        if (feedback.symptom() == Symptom.BALANCED) {
            return new Recommendation(current,
                    "Conserva la configuración y repite la tanda con condiciones similares para confirmar el equilibrio.");
        }

        // Java ejecuta sugerir según la clase concreta del objeto que implementa ReglaAjuste.
        for (ReglaAjuste regla : REGLAS) {
            if (regla.admite(feedback.symptom())) {
                Recommendation proposed = regla.sugerir(track, current, feedback);
                if (proposed.setup().equals(current)) {
                    return new Recommendation(current,
                            "El ajuste sugerido ya está en el límite del juego. Conserva esta configuración y vuelve a evaluar el síntoma.");
                }
                return proposed;
            }
        }
        throw new IllegalStateException("No hay una regla para «" + feedback.symptom().label() + "».");
    }

    private interface ReglaAjuste {

        boolean admite(Symptom symptom);

        Recommendation sugerir(Track track, Setup current, Feedback feedback);
    }

    private static final class ReglaAerodinamica implements ReglaAjuste {

        @Override
        public boolean admite(Symptom symptom) {
            return symptom == Symptom.UNDERSTEER_FAST || symptom == Symptom.OVERSTEER_FAST
                    || symptom == Symptom.LOW_STRAIGHT_SPEED;
        }

        @Override
        public Recommendation sugerir(Track track, Setup current, Feedback feedback) {
            int intensity = feedback.intensity();
            return switch (feedback.symptom()) {
                case UNDERSTEER_FAST ->
                    new Recommendation(
                    current.adjust(intensity, Parameter.FRONT_WING),
                    "Aumenta el apoyo del eje delantero en curvas rápidas. Compara también la velocidad en recta.");
                case OVERSTEER_FAST ->
                    new Recommendation(
                    current.adjust(intensity, Parameter.REAR_WING),
                    "Aumenta el apoyo del eje trasero para buscar más estabilidad en curvas rápidas.");
                default ->
                    straightLine(track, current, intensity);
            };
        }

        private Recommendation straightLine(Track track, Setup current, int intensity) {
            int reduction = switch (track) {
                case MONZA ->
                    intensity;
                case SPA ->
                    Math.min(2, intensity);
                case MONACO, BARCELONA, SUZUKA ->
                    1;
            };
            String explanation = switch (track) {
                case MONZA ->
                    "Reduce la carga en los alerones para ganar velocidad en las rectas largas. Comprueba la estabilidad en las chicanas.";
                case SPA ->
                    "Reduce un poco la carga para ganar velocidad en Kemmel. Comprueba el apoyo en Raidillon y en el sector medio.";
                case MONACO, BARCELONA, SUZUKA ->
                    "Quita un punto de ala para comparar la velocidad en recta con el apoyo que pierdes en curvas.";
            };
            return new Recommendation(current.adjust(-reduction, Parameter.FRONT_WING, Parameter.REAR_WING), explanation);
        }
    }

    private static final class ReglaCamber implements ReglaAjuste {

        @Override
        public boolean admite(Symptom symptom) {
            return symptom == Symptom.FRONT_INSIDE_HOT || symptom == Symptom.REAR_INSIDE_HOT;
        }

        @Override
        public Recommendation sugerir(Track track, Setup current, Feedback feedback) {
            boolean front = feedback.symptom() == Symptom.FRONT_INSIDE_HOT;
            Parameter parameter = front ? Parameter.FRONT_CAMBER : Parameter.REAR_CAMBER;
            String axle = front ? "delantera" : "trasera";
            return new Recommendation(current.adjust(feedback.intensity(), parameter),
                    "Acerca la caída " + axle + " a cero para reducir la carga sobre el borde interior. "
                    + "Compara su temperatura con el centro y el exterior.");
        }
    }

    private static final class ReglaPresionLlantas implements ReglaAjuste {

        @Override
        public boolean admite(Symptom symptom) {
            return symptom == Symptom.FRONT_TYRES_HOT || symptom == Symptom.REAR_TYRES_HOT;
        }

        @Override
        public Recommendation sugerir(Track track, Setup current, Feedback feedback) {
            boolean front = feedback.symptom() == Symptom.FRONT_TYRES_HOT;
            Parameter left = front ? Parameter.FRONT_LEFT_PRESSURE : Parameter.REAR_LEFT_PRESSURE;
            Parameter right = front ? Parameter.FRONT_RIGHT_PRESSURE : Parameter.REAR_RIGHT_PRESSURE;
            String axle = front ? "delanteras" : "traseras";
            return new Recommendation(current.adjust(-feedback.intensity(), left, right),
                    "Prueba menos presión en las llantas " + axle + ". "
                    + "Compara la temperatura del eje después de varias vueltas al mismo ritmo.");
        }
    }

    private static final class ReglaDiferencial implements ReglaAjuste {

        @Override
        public boolean admite(Symptom symptom) {
            return symptom == Symptom.UNDERSTEER_ENTRY || symptom == Symptom.OVERSTEER_ENTRY
                    || symptom == Symptom.WHEELSPIN_EXIT;
        }

        @Override
        public Recommendation sugerir(Track track, Setup current, Feedback feedback) {
            int intensity = feedback.intensity();
            return switch (feedback.symptom()) {
                case UNDERSTEER_ENTRY ->
                    new Recommendation(
                    current.adjust(-intensity, Parameter.OFF_THROTTLE),
                    "Abre un poco el diferencial sin acelerar para facilitar el giro al entrar en curva.");
                case OVERSTEER_ENTRY ->
                    new Recommendation(
                    current.adjust(intensity, Parameter.OFF_THROTTLE),
                    "Cierra un poco el diferencial sin acelerar para dar estabilidad al eje trasero al iniciar el giro.");
                default ->
                    new Recommendation(current.adjust(-2 * intensity, Parameter.ON_THROTTLE),
                    "Abre un poco el diferencial al acelerar y comprueba si la entrega de potencia resulta más progresiva.");
            };
        }
    }

    private static final class ReglaFrenos implements ReglaAjuste {

        @Override
        public boolean admite(Symptom symptom) {
            return symptom == Symptom.FRONT_LOCKUP || symptom == Symptom.REAR_LOCKUP;
        }

        @Override
        public Recommendation sugerir(Track track, Setup current, Feedback feedback) {
            boolean front = feedback.symptom() == Symptom.FRONT_LOCKUP;
            int ticks = front ? -feedback.intensity() : feedback.intensity();
            Setup revised = current.adjust(ticks, Parameter.FRONT_BRAKE_BIAS);
            if (revised.equals(current)) {
                return new Recommendation(current.adjust(-feedback.intensity(), Parameter.BRAKE_PRESSURE),
                        "El reparto llegó a su límite. Prueba a reducir la presión de frenado y compara la distancia y el bloqueo.");
            }
            String destination = front ? "trasero" : "delantero";
            String blocked = front ? "delanteros" : "traseros";
            return new Recommendation(revised,
                    "Desplaza un poco la frenada hacia el eje " + destination + " para reducir la carga sobre los frenos "
                    + blocked + ".");
        }
    }
}

}
