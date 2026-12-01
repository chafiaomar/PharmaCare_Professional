package ma.pharmacie;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField("admin", 18);
    private final JPasswordField password = new JPasswordField("admin123", 18);
    private static final Color NAVY = new Color(20, 48, 65);
    private static final Color TEAL = new Color(20, 145, 128);

    public LoginFrame() {
        setTitle("PharmaCare | Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 340);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(243, 248, 247));
        JPanel head = new JPanel();
        head.setBackground(NAVY);
        head.setBorder(new EmptyBorder(25, 20, 25, 20));
        JLabel brand = new JLabel("✚ PharmaCare");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 27));
        head.add(brand);

        JPanel form = new JPanel(new GridLayout(2, 2, 12, 14));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(28, 32, 22, 32));
        form.add(new JLabel("Nom d'utilisateur"));
        form.add(username);
        form.add(new JLabel("Mot de passe"));
        form.add(password);

        JButton login = new JButton("Se connecter");
        login.setBackground(TEAL);
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);
        login.setFont(new Font("SansSerif", Font.BOLD, 14));
        login.addActionListener(e -> authenticate());

        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(new EmptyBorder(0, 25, 22, 25));
        bottom.add(login);

        root.add(head, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(login);
    }

    private void authenticate() {
        String sql = "SELECT id, nom_utilisateur, role FROM utilisateur WHERE nom_utilisateur=? AND mot_de_passe=?";
        try (Connection c = DB.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username.getText().trim());
            p.setString(2, new String(password.getPassword()));
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    dispose();
                    new PharmaCareFrame(r.getString("nom_utilisateur"), r.getString("role")).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Identifiants incorrects.", "Connexion refusée", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Connexion MySQL impossible. Vérifiez MySQL, database.sql et DB.java.\n" + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
