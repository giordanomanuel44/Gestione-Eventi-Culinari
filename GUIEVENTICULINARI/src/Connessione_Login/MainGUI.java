package Connessione_Login;

import javax.swing.*;
import java.awt.*;
import Partecipante.*;
import FoodTruck.*;
import Insegnante_Giudice.*;

public class MainGUI extends JFrame {
    private String username, ruolo;

    public MainGUI(String username, String ruolo) {
        this.username = username;
        this.ruolo = ruolo;

        setTitle("Benvenuto " + username);
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.add(new JLabel("Benvenuto " + username + " - Ruolo: " + ruolo, SwingConstants.CENTER));

        JButton openRoleGUI = new JButton("Accedi al tuo spazio");
        openRoleGUI.addActionListener(e -> openUserGUI());
        panel.add(openRoleGUI);

        add(panel);
    }

    private void openUserGUI() {
        switch (ruolo) {
            case "Partecipante" -> new PartecipanteGUI(username).setVisible(true);
            case "FoodTruck" -> new FoodTruckGUI(username).setVisible(true);
            case "Insegnante" -> new InsegnanteGUI(username).setVisible(true);
        }
        dispose();
    }
}