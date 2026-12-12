package lab09progra02;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import lab09progra02.logica.Paqueteinfo;
import lab09progra02.logica.Repartidorestado;
import lab09progra02.logica.Repartidorhilo;
import lab09progra02.logica.Rutasasignador;

public class Repartidortarjeta extends JPanel {
    private final Repartidorhilo repartidor;
    private final JLabel lblEstado = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblDetalle = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblEntregados = new JLabel();
    private final JProgressBar barraCarga;
    private final DefaultListModel<Paqueteinfo> modelo = new DefaultListModel<>();

    public Repartidortarjeta(Repartidorhilo r) {
        this.repartidor = r;
        setLayout(new BorderLayout(3, 3));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(108, 117, 125)),
                        "[=]> " + r.getNombre() + " - " + Rutasasignador.nombreRuta(r.getRuta()),
                        0, 0, new Font("Segoe UI", Font.BOLD, 12)),
                BorderFactory.createEmptyBorder(2, 4, 4, 4)));

        lblEstado.setOpaque(true);
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstado.setForeground(Color.WHITE);
        lblDetalle.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblEntregados.setFont(Zonapanel.MONO);

        barraCarga = new JProgressBar(0, r.getCapacidad());
        barraCarga.setStringPainted(true);

        JPanel arriba = new JPanel(new GridLayout(4, 1, 2, 2));
        arriba.setOpaque(false);
        arriba.add(lblEstado);
        arriba.add(lblDetalle);
        arriba.add(barraCarga);
        arriba.add(lblEntregados);
        add(arriba, BorderLayout.NORTH);

        JList<Paqueteinfo> lista = new JList<>(modelo);
        lista.setFont(Zonapanel.MONO);
        lista.setCellRenderer(new Zonapanel.Paqueterenderer());
        lista.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        lista.setVisibleRowCount(-1);
        JScrollPane sp = new JScrollPane(lista);
        sp.setPreferredSize(new Dimension(150, 45));
        add(sp, BorderLayout.CENTER);
        actualizar();
    }

    public void actualizar() {
        Repartidorestado e = repartidor.getEstado();
        lblEstado.setText(e.toString().replace('_', ' '));
        lblEstado.setBackground(colorDe(e));
        String det = repartidor.getDetalle();
        lblDetalle.setText(det == null || det.isEmpty() ? " " : det);
        int carga = repartidor.cargaActual();
        barraCarga.setValue(carga);
        barraCarga.setString("Carga: " + carga + " / " + repartidor.getCapacidad());
        lblEntregados.setText("Entregados: " + repartidor.getEntregados());
        modelo.clear();
        repartidor.copiaCarga().recorrer(modelo::addElement);
    }

    private Color colorDe(Repartidorestado e) {
        switch (e) {
            case DISPONIBLE:
                return new Color(25, 135, 84);
            case CARGANDO:
                return new Color(214, 160, 0);
            case EN_RUTA:
                return new Color(13, 110, 253);
            case ENTREGANDO:
                return new Color(111, 66, 193);
            case REGRESANDO:
                return new Color(32, 160, 180);
            default:
                return new Color(220, 53, 69);
        }
    }
}
