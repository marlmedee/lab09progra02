package lab09progra02;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import lab09progra02.estructuras.ListaEnlazada;
import lab09progra02.logica.Paqueteinfo;

public class Zonapanel extends JPanel {
    static final Font MONO = new Font("Consolas", Font.PLAIN, 12);
    static final Font MONO_NEGRITA = new Font("Consolas", Font.BOLD, 12);

    private final int capacidad;
    private final JProgressBar barra;
    private final DefaultListModel<Paqueteinfo> modelo = new DefaultListModel<>();
    private final JList<Paqueteinfo> lista = new JList<>(modelo);
    private final JTextArea actividad;

    public Zonapanel(String titulo, int capacidad, boolean conActividad) {
        this.capacidad = capacidad;
        setLayout(new BorderLayout(4, 4));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(52, 58, 64)), titulo,
                        0, 0, new Font("Segoe UI", Font.BOLD, 13)),
                BorderFactory.createEmptyBorder(2, 4, 4, 4)));

        if (capacidad > 0) {
            barra = new JProgressBar(0, capacidad);
            barra.setStringPainted(true);
            barra.setPreferredSize(new Dimension(100, 20));
            add(barra, BorderLayout.NORTH);
        } else {
            barra = null;
        }

        lista.setFont(MONO);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new Paqueterenderer());
        lista.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        lista.setVisibleRowCount(-1);
        lista.setToolTipText("Doble clic para ver la ficha del paquete");
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && lista.getSelectedValue() != null) {
                    mostrarFicha(Zonapanel.this, lista.getSelectedValue());
                }
            }
        });
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        if (conActividad) {
            actividad = new JTextArea(3, 10);
            actividad.setEditable(false);
            actividad.setFont(MONO_NEGRITA);
            actividad.setForeground(new Color(13, 110, 253));
            actividad.setBackground(new Color(240, 245, 255));
            actividad.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            add(actividad, BorderLayout.SOUTH);
        } else {
            actividad = null;
        }
    }

    public void actualizar(ListaEnlazada<Paqueteinfo> paquetes) {
        Paqueteinfo seleccionado = lista.getSelectedValue();
        modelo.clear();
        paquetes.recorrer(modelo::addElement);
        if (seleccionado != null && modelo.contains(seleccionado)) {
            lista.setSelectedValue(seleccionado, false);
        }
        if (barra != null) {
            int n = paquetes.tamano();
            barra.setValue(Math.min(n, capacidad));
            barra.setString(n + " / " + capacidad + " paquetes");
            double ocupacion = n / (double) capacidad;
            if (ocupacion >= 1.0) {
                barra.setForeground(new Color(220, 53, 69));
            } else if (ocupacion >= 0.7) {
                barra.setForeground(new Color(253, 126, 20));
            } else {
                barra.setForeground(new Color(25, 135, 84));
            }
        }
    }

    public void setActividad(String texto) {
        if (actividad != null && !actividad.getText().equals(texto)) {
            actividad.setText(texto);
        }
    }

    static void mostrarFicha(Component padre, Paqueteinfo p) {
        JTextArea area = new JTextArea(p.ficha());
        area.setFont(MONO);
        area.setEditable(false);
        JOptionPane.showMessageDialog(padre, area, "Paquete " + p.getCodigo(), JOptionPane.INFORMATION_MESSAGE);
    }

    static class Paqueterenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Paqueteinfo) {
                Paqueteinfo p = (Paqueteinfo) value;
                String hex = String.format("#%06x", p.getPrioridad().getColor().getRGB() & 0xFFFFFF);
                String extra = p.getIntentos() > 0 ? " <font color='#888888'>(" + p.getIntentos() + ")</font>" : "";
                l.setText("<html><font color='" + hex + "'>&#9679;</font> " + p.getCodigo() + extra + "</html>");
                l.setToolTipText(p.getPrioridad() + " - " + p.getCiudad() + " - " + p.getPeso() + " kg - " + p.getEstado());
            }
            l.setBorder(BorderFactory.createEmptyBorder(1, 3, 1, 6));
            return l;
        }
    }
}
