package lab09progra02;

import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public class Lab09progra02 {
    public static void main(String[] args) {
        FontUIResource fuente = new FontUIResource("Segoe UI", Font.PLAIN, 13);
        for (Object clave : UIManager.getDefaults().keySet().toArray()) {
            if (UIManager.get(clave) instanceof FontUIResource) {
                UIManager.put(clave, fuente);
            }
        }
        SwingUtilities.invokeLater(() -> new Principalventana().setVisible(true));
    }
}
