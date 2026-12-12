package lab09progra02;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import lab09progra02.logica.Distribucioncentro;
import lab09progra02.logica.Estadisticasdatos;
import lab09progra02.logica.Repartidorhilo;
import lab09progra02.logica.Rutasasignador;

public class Estadisticasdialogo extends JDialog {

    private static final Color BORDE = new Color(52, 58, 64);

    private final Distribucioncentro centro;
    private final Timer refresco;

    private final JLabel lblGenerados = valorGrande();
    private final JLabel lblEntregados = valorGrande();
    private final JLabel lblDevueltos = valorGrande();
    private final JLabel lblEnProceso = valorGrande();
    private final JLabel lblPendientes = valorGrande();
    private final JLabel lblIntentos = valorGrande();
    private final JLabel lblPromedio = valorGrande();
    private final JLabel lblEventos = valorGrande();

    private final JProgressBar barraEntregados = barra(new Color(25, 135, 84));
    private final JProgressBar barraDevueltos = barra(new Color(220, 53, 69));
    private final JProgressBar barraEnProceso = barra(new Color(13, 110, 253));
    private final JProgressBar barraPendientes = barra(new Color(214, 160, 0));

    private final JProgressBar[] barrasRepartidores;

    public Estadisticasdialogo(JFrame padre, Distribucioncentro centro) {
        super(padre, "Estadísticas", false);
        this.centro = centro;

        JPanel raiz = new JPanel(new BorderLayout(8, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel tarjetas = new JPanel(new GridLayout(2, 4, 8, 8));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("Generados", lblGenerados));
        tarjetas.add(tarjeta("Entregados", lblEntregados));
        tarjetas.add(tarjeta("Devueltos", lblDevueltos));
        tarjetas.add(tarjeta("En proceso", lblEnProceso));
        tarjetas.add(tarjeta("Pendientes", lblPendientes));
        tarjetas.add(tarjeta("Intentos fallidos", lblIntentos));
        tarjetas.add(tarjeta("Tiempo promedio", lblPromedio));
        tarjetas.add(tarjeta("Eventos registrados", lblEventos));
        raiz.add(tarjetas, BorderLayout.NORTH);

        JPanel distribucion = panel("DISTRIBUCIÓN DE PAQUETES", new GridLayout(4, 1, 4, 6));
        distribucion.add(fila("Entregados", barraEntregados));
        distribucion.add(fila("Devueltos", barraDevueltos));
        distribucion.add(fila("En proceso", barraEnProceso));
        distribucion.add(fila("Pendientes", barraPendientes));
        raiz.add(distribucion, BorderLayout.CENTER);

        Repartidorhilo[] reps = centro.getRepartidores();
        barrasRepartidores = new JProgressBar[reps.length];
        JPanel repartidores = panel("ENTREGAS POR REPARTIDOR", new GridLayout(reps.length, 1, 4, 6));
        for (int i = 0; i < reps.length; i++) {
            barrasRepartidores[i] = barra(new Color(111, 66, 193));
            repartidores.add(fila(reps[i].getNombre() + " (" + Rutasasignador.nombreRuta(reps[i].getRuta()) + ")",
                    barrasRepartidores[i]));
        }
        raiz.add(repartidores, BorderLayout.SOUTH);

        setContentPane(raiz);
        refresco = new Timer(500, e -> actualizar());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refresco.stop();
            }
        });
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        actualizar();
        pack();
        setSize(Math.max(getWidth(), 640), getHeight());
        setLocationRelativeTo(padre);
        refresco.start();
    }

    private void actualizar() {
        Estadisticasdatos s = centro.getEstadisticas();
        int generados = s.getGenerados();
        int entregados = s.getEntregados();
        int devueltos = s.getDevueltos();
        int enProceso = centro.getEnProceso();
        int pendientes = centro.getPendientes();

        lblGenerados.setText(String.valueOf(generados));
        lblEntregados.setText(String.valueOf(entregados));
        lblDevueltos.setText(String.valueOf(devueltos));
        lblEnProceso.setText(String.valueOf(enProceso));
        lblPendientes.setText(String.valueOf(pendientes));
        lblIntentos.setText(String.valueOf(s.getIntentosFallidos()));
        lblPromedio.setText(String.format("%.1f s", s.getTiempoPromedioSeg()));
        lblEventos.setText(String.valueOf(centro.getRegistro().getTotalEventos()));

        llenar(barraEntregados, entregados, generados);
        llenar(barraDevueltos, devueltos, generados);
        llenar(barraEnProceso, enProceso, generados);
        llenar(barraPendientes, pendientes, generados);

        Repartidorhilo[] reps = centro.getRepartidores();
        int max = 1;
        for (Repartidorhilo r : reps) {
            max = Math.max(max, r.getEntregados());
        }
        for (int i = 0; i < reps.length; i++) {
            int n = reps[i].getEntregados();
            barrasRepartidores[i].setMaximum(max);
            barrasRepartidores[i].setValue(n);
            barrasRepartidores[i].setString(n + " entregados");
        }
    }

    private void llenar(JProgressBar b, int valor, int total) {
        b.setMaximum(Math.max(total, 1));
        b.setValue(valor);
        int pct = total == 0 ? 0 : Math.round(valor * 100f / total);
        b.setString(valor + "  (" + pct + "%)");
    }

    private static JPanel panel(String titulo, LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo,
                        0, 0, new Font("Segoe UI", Font.BOLD, 13)),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        return p;
    }

    private static JPanel tarjeta(String titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo,
                        0, 0, new Font("Segoe UI", Font.BOLD, 12)),
                BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    private static JPanel fila(String etiqueta, JProgressBar barra) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(etiqueta);
        l.setPreferredSize(new Dimension(170, 22));
        p.add(l, BorderLayout.WEST);
        p.add(barra, BorderLayout.CENTER);
        return p;
    }

    private static JLabel valorGrande() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return l;
    }

    private static JProgressBar barra(Color color) {
        JProgressBar b = new JProgressBar();
        b.setStringPainted(true);
        b.setForeground(color);
        return b;
    }
}
