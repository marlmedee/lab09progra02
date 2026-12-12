package lab09progra02;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.text.BadLocationException;
import lab09progra02.estructuras.ListaEnlazada;
import lab09progra02.logica.Clasificadorhilo;
import lab09progra02.logica.Distribucioncentro;
import lab09progra02.logica.Empaquetadorhilo;
import lab09progra02.logica.Paqueteinfo;
import lab09progra02.logica.Repartidorhilo;
import lab09progra02.logica.Rutasasignador;
import lab09progra02.logica.Simulacioncontrol;
import lab09progra02.logica.Zonacapacidad;

public class Principalventana extends JFrame {
    private static final int MAX_LINEAS_LOG = 500;
    private static final Color FONDO = new Color(233, 236, 239);

    private final Distribucioncentro centro = new Distribucioncentro();

    private final JButton btnIniciar = boton("INICIAR");
    private final JButton btnPausar = boton("PAUSAR");
    private final JButton btnReanudar = boton("REANUDAR");
    private final JButton btnDetener = boton("DETENER");
    private final JButton btnReiniciar = boton("REINICIAR");
    private final JButton btnEstadisticas = boton("ESTADÍSTICAS");
    private final JLabel lblEstado = new JLabel();
    private final JTextField txtBuscar = new JTextField(9);

    private final Zonapanel pnlRecepcion = new Zonapanel("RECEPCIÓN", 10, false);
    private final Zonapanel pnlAlmacen = new Zonapanel("ALMACÉN", 20, false);
    private final Zonapanel pnlClasificacion = new Zonapanel("CLASIFICACIÓN", 10, true);
    private final Zonapanel pnlEmpaquetado = new Zonapanel("EMPAQUETADO", 8, true);
    private final Zonapanel[] pnlRutas = new Zonapanel[Rutasasignador.RUTAS.length];
    private final JProgressBar barraExpedicion = new JProgressBar(0, 15);
    private final Zonapanel pnlEntregados = new Zonapanel("ENTREGADOS", -1, false);
    private final Zonapanel pnlDevueltos = new Zonapanel("DEVUELTOS", -1, false);
    private final Repartidortarjeta[] tarjetas;
    private final JTextArea txtLog = new JTextArea();

    private volatile boolean ocupado = false;

    public Principalventana() {
        super("Sistema de Paquetería - Centro Logístico");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Repartidorhilo[] reps = centro.getRepartidores();
        tarjetas = new Repartidortarjeta[reps.length];
        for (int i = 0; i < reps.length; i++) {
            tarjetas[i] = new Repartidortarjeta(reps[i]);
        }

        JPanel raiz = new JPanel(new BorderLayout(6, 6));
        raiz.setBackground(FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        raiz.add(crearCabecera(), BorderLayout.NORTH);
        raiz.add(crearCentro(), BorderLayout.CENTER);
        raiz.add(crearRegistro(), BorderLayout.SOUTH);
        setContentPane(raiz);

        conectarEventos();
        centro.getRegistro().setOyente(linea -> SwingUtilities.invokeLater(() -> agregarLog(linea)));

        new Timer(300, e -> refrescar()).start();
        refrescar();

        setSize(1320, 880);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
    }

    private JComponent crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout(0, 4));
        cab.setOpaque(false);
        cab.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JLabel titulo = new JLabel("Centro Logístico - Sistema de Paquetería");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        derecha.setOpaque(false);
        txtBuscar.setToolTipText("Escribe el código (ej. PKG-005 o 5) y presiona Enter");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 13));
        derecha.add(new JLabel("Buscar:"));
        derecha.add(txtBuscar);
        derecha.add(lblEstado);

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(titulo, BorderLayout.WEST);
        arriba.add(derecha, BorderLayout.EAST);
        cab.add(arriba, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botones.setOpaque(false);
        botones.add(btnIniciar);
        botones.add(btnPausar);
        botones.add(btnReanudar);
        botones.add(btnDetener);
        botones.add(btnReiniciar);
        botones.add(btnEstadisticas);
        cab.add(botones, BorderLayout.CENTER);
        return cab;
    }

    private JComponent crearCentro() {
        JPanel centroPnl = new JPanel(new GridBagLayout());
        centroPnl.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.gridx = 0;
        g.weightx = 1;
        g.insets = new Insets(0, 0, 6, 0);

        JPanel fila1 = new JPanel(new GridLayout(1, 4, 6, 0));
        fila1.setOpaque(false);
        fila1.add(pnlRecepcion);
        fila1.add(pnlAlmacen);
        fila1.add(pnlClasificacion);
        fila1.add(pnlEmpaquetado);
        g.gridy = 0;
        g.weighty = 0.38;
        centroPnl.add(fila1, g);

        JPanel exp = new JPanel(new BorderLayout(4, 4));
        exp.setBackground(Color.WHITE);
        exp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(52, 58, 64)),
                        "EXPEDICIÓN", 0, 0, new Font("Segoe UI", Font.BOLD, 13)),
                BorderFactory.createEmptyBorder(2, 4, 4, 4)));
        barraExpedicion.setStringPainted(true);
        exp.add(barraExpedicion, BorderLayout.NORTH);
        JPanel rutas = new JPanel(new GridLayout(1, pnlRutas.length, 6, 0));
        rutas.setOpaque(false);
        for (int i = 0; i < pnlRutas.length; i++) {
            pnlRutas[i] = new Zonapanel(Rutasasignador.nombreRuta(Rutasasignador.RUTAS[i]), -1, false);
            rutas.add(pnlRutas[i]);
        }
        exp.add(rutas, BorderLayout.CENTER);
        g.gridy = 1;
        g.weighty = 0.22;
        centroPnl.add(exp, g);

        JPanel fila3 = new JPanel(new BorderLayout(6, 0));
        fila3.setOpaque(false);
        JPanel reps = new JPanel(new GridLayout(1, tarjetas.length, 6, 0));
        reps.setBackground(Color.WHITE);
        reps.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(52, 58, 64)),
                "REPARTIDORES", 0, 0, new Font("Segoe UI", Font.BOLD, 13)));
        for (Repartidortarjeta t : tarjetas) {
            reps.add(t);
        }
        fila3.add(reps, BorderLayout.CENTER);
        JPanel finales = new JPanel(new GridLayout(2, 1, 0, 6));
        finales.setOpaque(false);
        finales.setPreferredSize(new Dimension(230, 10));
        finales.add(pnlEntregados);
        finales.add(pnlDevueltos);
        fila3.add(finales, BorderLayout.EAST);
        g.gridy = 2;
        g.weighty = 0.40;
        g.insets = new Insets(0, 0, 0, 0);
        centroPnl.add(fila3, g);
        return centroPnl;
    }

    private JComponent crearRegistro() {
        txtLog.setEditable(false);
        txtLog.setFont(Zonapanel.MONO);
        txtLog.setBackground(new Color(33, 37, 41));
        txtLog.setForeground(new Color(173, 255, 173));
        txtLog.setRows(9);
        JScrollPane sp = new JScrollPane(txtLog);
        sp.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(52, 58, 64)),
                "REGISTRO DEL SISTEMA", 0, 0, new Font("Segoe UI", Font.BOLD, 13)));
        return sp;
    }

    private static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        return b;
    }

    private void conectarEventos() {
        btnIniciar.addActionListener(e -> {
            centro.iniciar();
            refrescar();
        });
        btnPausar.addActionListener(e -> {
            centro.pausar();
            refrescar();
        });
        btnReanudar.addActionListener(e -> {
            centro.reanudar();
            refrescar();
        });
        btnDetener.addActionListener(e -> enSegundoPlano(centro::detener));
        btnReiniciar.addActionListener(e -> enSegundoPlano(() -> {
            SwingUtilities.invokeLater(() -> txtLog.setText(""));
            centro.reiniciar();
        }));
        btnEstadisticas.addActionListener(e -> new Estadisticasdialogo(this, centro).setVisible(true));
        txtBuscar.addActionListener(e -> buscarPaquete());
    }

    private void enSegundoPlano(Runnable tarea) {
        if (ocupado) {
            return;
        }
        ocupado = true;
        refrescar();
        Thread t = new Thread(() -> {
            try {
                tarea.run();
            } finally {
                ocupado = false;
                SwingUtilities.invokeLater(this::refrescar);
            }
        }, "Control-GUI");
        t.setDaemon(true);
        t.start();
    }

    private void buscarPaquete() {
        String texto = txtBuscar.getText().trim().toUpperCase();
        if (texto.isEmpty()) {
            return;
        }
        if (texto.matches("\\d+")) {
            texto = String.format("PKG-%03d", Integer.parseInt(texto));
        }
        Paqueteinfo p = centro.buscar(texto);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No se encontró el paquete " + texto, "Buscar",
                    JOptionPane.WARNING_MESSAGE);
        } else {
            Zonapanel.mostrarFicha(this, p);
        }
    }

    private void refrescar() {
        pnlRecepcion.actualizar(centro.getRecepcion().copia());
        pnlAlmacen.actualizar(centro.getAlmacen().copia());
        pnlClasificacion.actualizar(centro.getClasificacion().copia());
        pnlEmpaquetado.actualizar(centro.getEmpaquetado().copia());

        StringBuilder sb = new StringBuilder();
        for (Clasificadorhilo c : centro.getClasificadores()) {
            Paqueteinfo p = c.getActual();
            sb.append("Clasificador ").append(c.getNumero()).append(" -> ")
                    .append(p == null ? "libre" : p.getCodigo() + " " + p.getEstado()).append('\n');
        }
        pnlClasificacion.setActividad(recortar(sb));
        sb.setLength(0);
        for (Empaquetadorhilo e : centro.getEmpaquetadores()) {
            Paqueteinfo p = e.getActual();
            sb.append("Empaquetador ").append(e.getNumero()).append(" -> ")
                    .append(p == null ? "libre" : p.getCodigo() + " " + p.getEstado()).append('\n');
        }
        pnlEmpaquetado.setActividad(recortar(sb));

        Zonacapacidad exp = centro.getExpedicion();
        ListaEnlazada<Paqueteinfo> todos = exp.copia();
        int n = todos.tamano();
        barraExpedicion.setValue(Math.min(n, exp.getCapacidad()));
        barraExpedicion.setString(n + " / " + exp.getCapacidad() + " paquetes");
        for (int i = 0; i < pnlRutas.length; i++) {
            String ruta = Rutasasignador.RUTAS[i];
            ListaEnlazada<Paqueteinfo> deRuta = new ListaEnlazada<>();
            todos.recorrer(p -> {
                if (ruta.equals(p.getRuta())) {
                    deRuta.agregar(p);
                }
            });
            pnlRutas[i].actualizar(deRuta);
        }

        for (Repartidortarjeta t : tarjetas) {
            t.actualizar();
        }
        pnlEntregados.actualizar(centro.getEntregados().copia());
        pnlDevueltos.actualizar(centro.getDevueltos().copia());

        actualizarBotones();
    }

    private String recortar(StringBuilder sb) {
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }
        return sb.length() == 0 ? "(sin trabajadores activos)" : sb.toString();
    }

    private void actualizarBotones() {
        Simulacioncontrol c = centro.getControl();
        boolean activo = c.isActivo();
        boolean pausado = c.isPausado();
        btnIniciar.setEnabled(!ocupado && !activo);
        btnPausar.setEnabled(!ocupado && activo && !pausado);
        btnReanudar.setEnabled(!ocupado && activo && pausado);
        btnDetener.setEnabled(!ocupado && activo);
        btnReiniciar.setEnabled(!ocupado);

        if (ocupado) {
            lblEstado.setText("Estado: PROCESANDO...");
        } else if (!activo) {
            lblEstado.setText("Estado: DETENIDA");
        } else if (pausado) {
            lblEstado.setText("Estado: PAUSADA");
        } else {
            lblEstado.setText("Estado: EN EJECUCIÓN");
        }
        lblEstado.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void agregarLog(String linea) {
        txtLog.append(linea + "\n");
        int sobrantes = txtLog.getLineCount() - MAX_LINEAS_LOG;
        if (sobrantes > 0) {
            try {
                txtLog.replaceRange("", 0, txtLog.getLineEndOffset(sobrantes - 1));
            } catch (BadLocationException ex) {
            }
        }
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}
