/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Roy
 */
public class MainF1 {
    private Main() {}
    
        public static void main(String[] args) {
        EventQueue.invokeLater(() -> createWindow().setVisible(true));
    }

    static JFrame createWindow() {
        Theme.install();
        JFrame frame = new JFrame("Vértice Racing Engineering | F1 22");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new Dashboard());

        // El espacio disponible varía según la pantalla y su escala.
        java.awt.Rectangle screen = frame.getGraphicsConfiguration().getBounds();
        Insets insets = frame.getToolkit().getScreenInsets(frame.getGraphicsConfiguration());
        int width = screen.width - insets.left - insets.right;
        int height = screen.height - insets.top - insets.bottom;
        frame.setMinimumSize(new Dimension(Math.min(895, width), Math.min(595, height)));
        frame.setSize(Math.min(1160, width - 16), Math.min(820, height - 34));
        frame.setLocationRelativeTo(null);
        return frame;
    }

    @SuppressWarnings("serial")
    private static final class Dashboard extends JPanel {
        private final Map<Track, CircuitSession> sessions = new EnumMap<>(Track.class);
        private final Map<Area, AreaEditor> areaEditors = new EnumMap<>(Area.class);
        private final Map<Area, JButton> areaButtons = new EnumMap<>(Area.class);
        private final JComboBox<Track> tracks = Theme.combo(
                new DefaultComboBoxModel<>(Track.values()), Track::label);
        private final JComboBox<Symptom> symptoms = Theme.combo(
                new DefaultComboBoxModel<>(Symptom.values()), Symptom::label, "Selecciona un síntoma…");
        private final JComboBox<Integer> intensities = Theme.combo(
                new DefaultComboBoxModel<>(new Integer[]{1, 2, 3}),
                level -> List.of("1 · Leve", "2 · Media", "3 · Alta").get(level - 1));
        private final JTextField notes = new JTextField();
        private final CarMap carMap = new CarMap(this::selectArea);
        private final JLabel trackFacts = Theme.label("", 14, Font.BOLD, TEXT);
        private final JTextArea trackStrategy = Theme.paragraph("", MUTED);
        private final JLabel areaTitle = Theme.label("", 23, Font.BOLD, TEXT);
        private final JTextArea areaDescription = Theme.paragraph("", MUTED);
        private final JTextArea result = Theme.paragraph("", MUTED);
        private final JButton apply = Theme.button("Aplicar propuesta", true);
        private final CardLayout areaLayout = new CardLayout();
        private final JPanel areaCards = Theme.transparent(areaLayout);

        private Track selectedTrack = Track.SPA;
        private Area selectedArea = Area.AERO;
        private boolean rendering;

        Dashboard() {
            super(new BorderLayout());
            setBackground(BACKGROUND);
            for (Track track : Track.values()) {
                sessions.put(track, new CircuitSession(Tuning.baseline(track)));
            }

            add(buildHeader(), BorderLayout.NORTH);

            JPanel content = new WorkspaceContent();
            content.setBackground(BACKGROUND);
            content.setBorder(new EmptyBorder(15, 22, 13, 22));
            addRow(content, buildTrackBar(), 0, 11);
            addRow(content, buildWorkspace(), 1, 11);
            addRow(content, buildFeedback(), 2, 0);

            JScrollPane scroll = new JScrollPane(content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            Theme.styleScrollBar(scroll.getVerticalScrollBar());
            scroll.getVerticalScrollBar().setUnitIncrement(22);
            JViewport viewport = scroll.getViewport();
            viewport.setBackground(BACKGROUND);
            add(scroll, BorderLayout.CENTER);

            tracks.addActionListener(event -> changeTrack());
            symptoms.setSelectedItem(null);
            symptoms.addActionListener(event -> {
                if (!rendering) {
                    session().feedbackEntered = symptoms.getSelectedItem() != null;
                    updateFeedback();
                }
            });
            intensities.addActionListener(event -> updateFeedback());
            notes.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) { updateFeedback(); }

                @Override
                public void removeUpdate(DocumentEvent event) { updateFeedback(); }

                @Override
                public void changedUpdate(DocumentEvent event) { updateFeedback(); }
            });
            renderTrack();
        }

        private static void addRow(JPanel panel, JComponent component, int row, int gapAfter) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = row;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.insets = new Insets(0, 0, gapAfter, 0);
            panel.add(component, constraints);
        }

        private JPanel buildHeader() {
            JPanel header = new JPanel(new BorderLayout(13, 0));
            header.setBackground(HEADER);
            header.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(13, 22, 13, 22)));
            header.add(new TeamMark(), BorderLayout.WEST);
            JPanel identity = Theme.transparent(new BorderLayout(0, 3));
            identity.add(Theme.label("Vértice Racing Engineering", 24, Font.BOLD, TEXT), BorderLayout.NORTH);
            identity.add(Theme.label("Sistema de asistencia para la configuración y optimización de monoplazas",
                    13, Font.PLAIN, MUTED));
            header.add(identity, BorderLayout.CENTER);

            JLabel condition = Theme.label("F1 22  /  CONFIGURACIÓN EN SECO", 11, Font.BOLD, ACCENT);
            condition.setHorizontalAlignment(SwingConstants.RIGHT);
            header.add(condition, BorderLayout.EAST);
            return header;
        }

        private JPanel buildTrackBar() {
            JPanel bar = Theme.surface();
            bar.setLayout(new BorderLayout(18, 0));
            JPanel choice = Theme.transparent(new BorderLayout(0, 4));
            JLabel label = Theme.label("Circuito", 12, Font.BOLD, MUTED);
            label.setLabelFor(tracks);
            choice.add(label, BorderLayout.NORTH);
            tracks.setPreferredSize(new Dimension(254, 33));
            choice.add(tracks);
            bar.add(choice, BorderLayout.WEST);

            JPanel facts = Theme.transparent(new BorderLayout(0, 5));
            facts.add(trackFacts, BorderLayout.NORTH);
            trackStrategy.setRows(2);
            facts.add(trackStrategy, BorderLayout.CENTER);
            bar.add(facts, BorderLayout.CENTER);
            return bar;
        }

        private JPanel buildWorkspace() {
            JPanel workspace = Theme.transparent(new GridLayout(1, 2, 11, 0));
            workspace.add(buildCarPanel());
            workspace.add(buildSetupPanel());
            return workspace;
        }

        private JPanel buildCarPanel() {
            JPanel panel = Theme.surface();
            panel.setLayout(new BorderLayout(0, 8));
            JPanel title = Theme.transparent(new BorderLayout(0, 4));
            title.add(Theme.label("Mapa del monoplaza", 21, Font.BOLD, TEXT), BorderLayout.NORTH);
            title.add(Theme.label("Selecciona una zona para ver sus ajustes.", 13, Font.PLAIN, MUTED));
            panel.add(title, BorderLayout.NORTH);

            carMap.setPreferredSize(new Dimension(460, 278));
            panel.add(carMap, BorderLayout.CENTER);

            JPanel areas = Theme.transparent(new GridLayout(1, Area.values().length, 5, 0));
            for (Area area : Area.values()) {
                JButton button = Theme.button(switch (area) {
                    case AERO -> "Aero";
                    case CAMBER -> "Caída";
                    case TYRES -> "Llantas";
                    case DIFFERENTIAL -> "Diferencial";
                    case BRAKES -> "Frenos";
                }, false);
                button.getAccessibleContext().setAccessibleName(area.label());
                button.setToolTipText(area.label());
                button.addActionListener(event -> selectArea(area));
                areaButtons.put(area, button);
                areas.add(button);
            }
            panel.add(areas, BorderLayout.SOUTH);
            return panel;
        }

        private JPanel buildSetupPanel() {
            JPanel panel = Theme.surface();
            panel.setLayout(new BorderLayout(0, 8));

            JPanel title = Theme.transparent(new BorderLayout(0, 4));
            title.add(Theme.label("REGLAJE DEL MONOPLAZA", 11, Font.BOLD, ACCENT), BorderLayout.NORTH);
            title.add(areaTitle, BorderLayout.CENTER);
            areaDescription.setRows(2);
            title.add(areaDescription, BorderLayout.SOUTH);
            panel.add(title, BorderLayout.NORTH);

            int tableHeight = 150;
            areaCards.setPreferredSize(new Dimension(405, tableHeight));
            for (Area area : Area.values()) {
                AreaEditor editor = new AreaEditor(area);
                areaEditors.put(area, editor);
                areaCards.add(editor.panel, area.name());
            }
            panel.add(areaCards, BorderLayout.CENTER);

            JPanel decision = Theme.transparent(new BorderLayout(0, 8));
            decision.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                    new EmptyBorder(8, 0, 0, 0)));
            result.setRows(3);
            decision.add(result, BorderLayout.CENTER);

            JPanel actions = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            JButton reset = Theme.button("Restablecer base", false);
            reset.addActionListener(event -> resetSetup());
            apply.addActionListener(event -> applyProposal());
            actions.add(reset);
            actions.add(apply);
            decision.add(actions, BorderLayout.SOUTH);
            panel.add(decision, BorderLayout.SOUTH);
            return panel;
        }

        private JPanel buildFeedback() {
            JPanel panel = Theme.surface();
            panel.setLayout(new BorderLayout(0, 8));
            JPanel heading = Theme.transparent(new BorderLayout(12, 0));
            heading.add(Theme.label("Antes de la siguiente vuelta", 19, Font.BOLD, TEXT), BorderLayout.WEST);
            JLabel help = Theme.label("Prueba el reglaje en F1 22 y cuéntanos cómo se comportó.", 12, Font.PLAIN, MUTED);
            help.setHorizontalAlignment(SwingConstants.RIGHT);
            heading.add(help, BorderLayout.CENTER);
            panel.add(heading, BorderLayout.NORTH);

            notes.setFont(Theme.font(13, Font.PLAIN));
            notes.setBackground(FIELD);
            notes.setForeground(TEXT);
            notes.setCaretColor(ACCENT);
            notes.setSelectionColor(new Color(35, 83, 91));
            notes.setSelectedTextColor(TEXT);
            notes.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 7, 5, 7)));
            notes.setToolTipText("Observaciones de la prueba, por ejemplo la curva donde ocurrió");
            symptoms.setToolTipText("Sensación principal que tuviste durante la prueba");
            intensities.setToolTipText("Cuánto afectó a la conducción el síntoma seleccionado");

            JPanel fields = Theme.transparent(new GridBagLayout());
            addField(fields, named("Síntoma", symptoms), 0, 0.39);
            addField(fields, named("Intensidad", intensities), 1, 0.17);
            addField(fields, named("Notas (opcional)", notes), 2, 0.44);

            JButton generate = Theme.button("Generar propuesta", true);
            generate.addActionListener(event -> generateProposal());
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 3;
            c.anchor = GridBagConstraints.SOUTH;
            fields.add(generate, c);
            panel.add(fields, BorderLayout.CENTER);
            return panel;
        }

        private static void addField(JPanel panel, JComponent field, int column, double weight) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = column;
            constraints.weightx = weight;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.insets = new Insets(0, 0, 0, 8);
            constraints.anchor = GridBagConstraints.SOUTH;
            panel.add(field, constraints);
        }

        private static JPanel named(String text, JComponent field) {
            JPanel panel = Theme.transparent(new BorderLayout(0, 4));
            JLabel label = Theme.label(text, 12, Font.BOLD, MUTED);
            label.setLabelFor(field);
            panel.add(label, BorderLayout.NORTH);
            field.setPreferredSize(new Dimension(130, 34));
            panel.add(field, BorderLayout.CENTER);
            return panel;
        }

        private CircuitSession session() {
            return sessions.get(selectedTrack);
        }

        private void changeTrack() {
            Track target = (Track) tracks.getSelectedItem();
            if (rendering || target == null || target == selectedTrack) {
                return;
            }
            if (!commitAdjustments()) {
                rendering = true;
                tracks.setSelectedItem(selectedTrack);
                rendering = false;
                return;
            }
            selectedTrack = target;
            renderTrack();
        }

        private void selectArea(Area area) {
            if (!commitAdjustments()) {
                carMap.setRegion(selectedArea);
                return;
            }
            selectedArea = area;
            renderArea();
        }

        private void renderTrack() {
            rendering = true;
            trackFacts.setText(String.join("   ·   ", selectedTrack.characteristics()));
            trackFacts.setToolTipText(selectedTrack.profile());
            trackStrategy.setText(selectedTrack.strategy());
            trackStrategy.setToolTipText(selectedTrack.profile());
            tracks.setSelectedItem(selectedTrack);
            symptoms.setSelectedItem(session().feedbackEntered ? session().feedback.symptom() : null);
            intensities.setSelectedItem(session().feedback.intensity());
            notes.setText(session().feedback.notes());
            rendering = false;
            renderArea();
        }

        private void renderArea() {
            rendering = true;
            AreaEditor editor = areaEditors.get(selectedArea);
            areaLayout.show(areaCards, selectedArea.name());
            areaTitle.setText(selectedArea.label());
            areaDescription.setText(selectedArea.description());
            carMap.setRegion(selectedArea);
            for (Map.Entry<Area, JButton> entry : areaButtons.entrySet()) {
                entry.getValue().putClientProperty("active", entry.getKey() == selectedArea);
                entry.getValue().repaint();
            }
            editor.renderValues(session().current, session().proposal);
            rendering = false;
            renderResult();
        }

        private void renderResult() {
            CircuitSession active = session();
            result.setText(active.status);
            result.setForeground(active.warning ? AMBER : MUTED);
            result.setCaretPosition(0);
            apply.setEnabled(active.proposal != null && !active.proposal.equals(active.current));
        }

        private void updateFeedback() {
            if (rendering) {
                return;
            }
            CircuitSession active = session();
            Feedback updated = new Feedback(
                    active.feedbackEntered ? (Symptom) symptoms.getSelectedItem() : Symptom.BALANCED,
                    (Integer) intensities.getSelectedItem(),
                    notes.getText());
            if (active.proposal != null && (active.feedback.symptom() != updated.symptom()
                    || active.feedback.intensity() != updated.intensity())) {
                active.proposal = null;
                active.warning = false;
                active.status = "Retroalimentación actualizada. Genera una propuesta con los datos seleccionados.";
                areaEditors.get(selectedArea).renderProposal(active.current, null);
                renderResult();
            }
            active.feedback = updated;
        }

        private void updateSetting(Parameter parameter, double value) {
            if (rendering) {
                return;
            }
            CircuitSession active = session();
            Setup updated = active.current.with(parameter, value);
            if (!active.current.equals(updated)) {
                active.current = updated;
                active.proposal = null;
                active.warning = false;
                active.status = "Reglaje actual actualizado. Haz una prueba y registra tu retroalimentación.";
                areaEditors.get(selectedArea).renderProposal(active.current, null);
                renderResult();
            }
        }

        private boolean commitAdjustments() {
            AreaEditor editor = areaEditors.get(selectedArea);
            if (editor == null) {
                return true;
            }
            for (Map.Entry<Parameter, JSpinner> entry : editor.inputs.entrySet()) {
                Parameter parameter = entry.getKey();
                JSpinner spinner = entry.getValue();
                try {
                    spinner.commitEdit();
                } catch (ParseException | IllegalArgumentException exception) {
                    session().warning = true;
                    session().status = "Revisa «" + parameter.label() + "». Rango permitido de "
                            + parameter.format(parameter.min()) + " a " + parameter.format(parameter.max()) + ".";
                    renderResult();
                    JFormattedTextField input = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
                    input.requestFocusInWindow();
                    input.selectAll();
                    return false;
                }
            }
            return true;
        }

        private void generateProposal() {
            if (!commitAdjustments()) {
                return;
            }
            CircuitSession active = session();
            if (!active.feedbackEntered) {
                symptoms.requestFocusInWindow();
                active.warning = true;
                active.status = "Selecciona el síntoma observado. Usa «Sin problemas» si el monoplaza se sintió estable.";
                renderResult();
                return;
            }
            Recommendation recommendation = Tuning.recommend(selectedTrack, active.current, active.feedback);
            active.proposal = recommendation.setup();
            active.warning = false;
            active.status = recommendation.explanation();

            List<Area> changedAreas = new ArrayList<>();
            for (Area area : Area.values()) {
                for (Parameter parameter : Parameter.values()) {
                    if (parameter.area() == area
                            && Double.compare(active.current.value(parameter), active.proposal.value(parameter)) != 0) {
                        changedAreas.add(area);
                        break;
                    }
                }
            }
            if (!changedAreas.isEmpty()) {
                selectedArea = changedAreas.get(0);
                if (changedAreas.size() > 1) {
                    StringJoiner names = new StringJoiner(", ");
                    changedAreas.forEach(area -> names.add(area.label()));
                    active.status += " Áreas con cambios: " + names + ".";
                }
            }
            renderArea();
        }

        private void applyProposal() {
            if (!commitAdjustments()) {
                return;
            }
            CircuitSession active = session();
            if (active.proposal == null || active.proposal.equals(active.current)) {
                return;
            }
            active.current = active.proposal;
            active.proposal = null;
            active.warning = false;
            active.status = "Propuesta aplicada al perfil. Copia los valores al menú de reglajes de F1 22 y vuelve a probar.";
            renderArea();
        }

        private void resetSetup() {
            CircuitSession active = session();
            active.current = Tuning.baseline(selectedTrack);
            active.proposal = null;
            active.warning = false;
            active.status = "Reglaje base de " + selectedTrack.shortName() + " restaurado.";
            renderArea();
        }

        private final class AreaEditor {
            private final JPanel panel = Theme.transparent(new GridBagLayout());
            private final Map<Parameter, JSpinner> inputs = new EnumMap<>(Parameter.class);
            private final Map<Parameter, JLabel> suggestions = new EnumMap<>(Parameter.class);

            AreaEditor(Area area) {
                addCell(Theme.label("Parámetro", 12, Font.BOLD, MUTED), 0, 0);
                addCell(Theme.label("Actual", 12, Font.BOLD, MUTED), 1, 0);
                addCell(Theme.label("Propuesta", 12, Font.BOLD, MUTED), 2, 0);
                int row = 1;
                for (Parameter parameter : Parameter.values()) {
                    if (parameter.area() == area) {
                        addParameter(parameter, row++);
                    }
                }
                GridBagConstraints space = new GridBagConstraints();
                space.gridx = 0;
                space.gridy = row;
                space.weighty = 1;
                panel.add(Box.createVerticalGlue(), space);
            }

            private void addParameter(Parameter parameter, int row) {
                JSpinner input = new JSpinner(new ParameterSpinnerModel(parameter));
                String pattern = switch (parameter.unit()) {
                    case "°" -> "0.00";
                    case "psi" -> "0.0";
                    default -> "0";
                };
                JSpinner.NumberEditor editor = new JSpinner.NumberEditor(input, pattern);
                DecimalFormat format = editor.getFormat();
                format.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
                format.setGroupingUsed(false);
                format.setRoundingMode(RoundingMode.HALF_UP);
                JFormattedTextField field = editor.getTextField();
                field.setFormatterFactory(new DefaultFormatterFactory(new ParameterFormatter(format, parameter)));
                field.setFocusLostBehavior(JFormattedTextField.PERSIST);
                field.setForeground(TEXT);
                field.setBackground(FIELD);
                field.setCaretColor(ACCENT);
                field.setSelectedTextColor(TEXT);
                field.setSelectionColor(new Color(35, 83, 91));
                field.setFont(Theme.font(13, Font.BOLD));
                field.setBorder(new EmptyBorder(2, 4, 2, 4));
                input.setEditor(editor);
                input.setBorder(BorderFactory.createLineBorder(BORDER));
                input.setPreferredSize(new Dimension(89, 28));
                field.setToolTipText("Rango: " + parameter.format(parameter.min()) + " a "
                        + parameter.format(parameter.max()));
                field.getAccessibleContext().setAccessibleName(parameter.label());
                input.getAccessibleContext().setAccessibleName(parameter.label());
                input.addChangeListener(event -> updateSetting(parameter, ((Number) input.getValue()).doubleValue()));

                JLabel name = Theme.label(parameter.label()
                        + (parameter.unit().isEmpty() ? "" : " (" + parameter.unit() + ")"), 13, Font.PLAIN, TEXT);
                name.setLabelFor(input);
                JLabel suggestion = Theme.label("—", 13, Font.BOLD, TEXT);
                suggestion.setPreferredSize(new Dimension(92, 25));
                suggestion.setHorizontalAlignment(SwingConstants.CENTER);
                inputs.put(parameter, input);
                suggestions.put(parameter, suggestion);
                addCell(name, 0, row);
                addCell(input, 1, row);
                addCell(suggestion, 2, row);
            }

            private void addCell(JComponent child, int column, int row) {
                GridBagConstraints c = new GridBagConstraints();
                c.gridx = column;
                c.gridy = row;
                c.fill = GridBagConstraints.HORIZONTAL;
                c.weightx = column == 0 ? 1 : 0;
                if (row == 0 && column > 0 && child instanceof JLabel label) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                }
                c.insets = new Insets(0, 0, row == 0 ? 8 : 4, column == 2 ? 0 : 8);
                panel.add(child, c);
            }

            private void renderValues(Setup current, Setup proposal) {
                inputs.forEach((parameter, input) -> {
                    input.setValue(current.value(parameter));
                    // Reescribe también el campo si contenía un texto aún sin confirmar.
                    ((JSpinner.DefaultEditor) input.getEditor()).getTextField().setValue(current.value(parameter));
                });
                renderProposal(current, proposal);
            }

            private void renderProposal(Setup current, Setup proposal) {
                suggestions.forEach((parameter, label) -> {
                    boolean changed = proposal != null
                            && Double.compare(current.value(parameter), proposal.value(parameter)) != 0;
                    label.setForeground(changed ? ACCENT : MUTED);
                    label.setText(proposal == null ? "—" : parameter.format(proposal.value(parameter)));
                });
            }
        }
    }

    private static final class CircuitSession {
        private Setup current;
        private Setup proposal;
        private Feedback feedback = new Feedback(Symptom.BALANCED, 2, "");
        private boolean feedbackEntered;
        private boolean warning;
        private String status = "Reglaje base listo. Puedes ajustar la columna Actual o generar una propuesta tras una vuelta.";

        CircuitSession(Setup baseline) {
            current = baseline;
        }
    }

    @SuppressWarnings("serial")
    private static final class WorkspaceContent extends JPanel implements Scrollable {
        WorkspaceContent() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 22; }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(22, visible.height - 22);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    @SuppressWarnings("serial")
    private static final class ParameterFormatter extends NumberFormatter {
        private final Parameter parameter;

        ParameterFormatter(DecimalFormat format, Parameter parameter) {
            super(format);
            this.parameter = parameter;
        }

        @Override
        public Object stringToValue(String text) throws ParseException {
            String number = text.strip().replace(',', '.');
            if (!number.matches("-?\\d+(\\.\\d+)?")) {
                throw new ParseException("Introduce un valor numérico.", 0);
            }
            double value = Double.parseDouble(number);
            if (value < parameter.min() || value > parameter.max()) {
                throw new ParseException("Valor fuera del rango permitido.", 0);
            }
            return parameter.normalize(value);
        }
    }

    @SuppressWarnings("serial")
    private static final class ParameterSpinnerModel extends SpinnerNumberModel {
        private final Parameter parameter;

        ParameterSpinnerModel(Parameter parameter) {
            super(parameter.min(), parameter.min(), parameter.max(), parameter.step());
            this.parameter = parameter;
        }

        @Override
        public Object getNextValue() { return step(1); }

        @Override
        public Object getPreviousValue() { return step(-1); }

        private Object step(int direction) {
            double current = getNumber().doubleValue();
            double next = parameter.normalize(current + direction * parameter.step());
            return current == next ? null : next;
        }
    }

    @SuppressWarnings("serial")
    private static final class TeamMark extends JComponent {
        TeamMark() {
            setPreferredSize(new Dimension(52, 49));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int top = (getHeight() - 45) / 2;
            g.setColor(new Color(18, 63, 69));
            g.fillRoundRect(0, top, 48, 45, 13, 13);
            g.setColor(new Color(60, 138, 143));
            g.drawRoundRect(0, top, 47, 44, 13, 13);
            g.setColor(ACCENT);
            g.fillPolygon(new int[]{10, 17, 24, 34, 40, 25}, new int[]{
                top + 13, top + 13, top + 30, top + 13, top + 13, top + 35}, 6);
            g.dispose();
        }
    }
}

}
