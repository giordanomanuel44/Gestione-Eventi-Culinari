package Partecipante;

import javax.swing.*;
import java.awt.*;

public class PartecipanteGUI extends JFrame {
    public PartecipanteGUI(String username) {
        setTitle("Benvenuto " + username);
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("🏫 Corsi", new CorsiPanel(username));
        tabbedPane.addTab("🍔 Ordini", new OrdiniPanel(username));
        tabbedPane.addTab("⭐ Recensioni", new RecensioniPanel(username));

        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PartecipanteGUI("mrossi").setVisible(true));
    }
}