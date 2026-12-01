package ma.pharmacie;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class PharmaCareFrame extends JFrame {
   private static final Color NAVY = new Color(18, 59, 50);
   private static final Color TEAL = new Color(21, 150, 107);
   private static final Color PALE = new Color(232, 243, 238);
   private static final Color INK = new Color(23, 61, 52);

   private static final Color TITLE_GREEN = new Color(50, 196, 141);
   private static final Color WHITE = Color.WHITE;

    private final String username;
    private final String role;
    private JPanel content;
    private JLabel pageTitle;

    public PharmaCareFrame(String username, String role) {
        this.username = username;
        this.role = role;
        setTitle("PharmaCare | Gestion de pharmacie");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1350, 850);
        setLocationRelativeTo(null);
        buildShell();
        showDashboard();
    }

    private void buildShell() {
        setLayout(new BorderLayout());
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 15, 20, 15));

        JLabel brand = new JLabel("✚ Pharmacie");
        brand.setForeground(Color.GREEN);
        brand.setFont(new Font("SansSerif", Font.BOLD, 24));
        brand.setBorder(new EmptyBorder(4, 8, 30, 0));
        sidebar.add(brand);

        addNav(sidebar, "▦   Tableau de bord", this::showDashboard);
        addNav(sidebar, "▣   Médicaments", () -> showCrud("medicament"));
        addNav(sidebar, "♙   Fournisseurs", () -> showCrud("fournisseur"));
        addNav(sidebar, "♧   Clients", () -> showCrud("client"));
        addNav(sidebar, "＋   Nouvelle vente", this::showSales);
        addNav(sidebar, "⇧   Approvisionnements", this::showSupply);
        addNav(sidebar, "▤   Historique des ventes", this::showSalesHistory);
        sidebar.add(Box.createVerticalGlue());
        JLabel foot = new JLabel("Gestion • Stock • Ventes");
        foot.setForeground(new Color(180, 205, 208));
        foot.setBorder(new EmptyBorder(8, 8, 12, 0));
        sidebar.add(foot);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(PALE);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(18, 28, 18, 28));
        pageTitle = new JLabel("Tableau de bord");
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 23));
        pageTitle.setForeground(INK);
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setBackground(Color.WHITE);
        JLabel user = new JLabel(username + " • " + role);
        user.setForeground(TEAL);
        user.setFont(new Font("SansSerif", Font.BOLD, 13));
        JButton logout = new JButton("Déconnexion");
        logout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Voulez-vous vous déconnecter ?", "Déconnexion", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        userPanel.add(user);
        userPanel.add(logout);
        top.add(pageTitle, BorderLayout.WEST);
        top.add(userPanel, BorderLayout.EAST);

        content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(PALE);
        content.setBorder(new EmptyBorder(24, 28, 26, 28));
        main.add(top, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);
    }

    private void addNav(JPanel sidebar, String label, Runnable action) {
        JButton b = new JButton(label);
        b.setMaximumSize(new Dimension(205, 46));
        b.setPreferredSize(new Dimension(205, 46));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(new Color(23, 61, 52));
        b.setBackground(new Color(176, 224, 195));
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        b.setBorder(new EmptyBorder(0, 12, 0, 4));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private void setPage(String title, JComponent component) {
        pageTitle.setText(title);
        content.removeAll();
        content.add(component, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel pagePanel() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(PALE);
        return p;
    }

    private JButton actionButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(21, 150, 107));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        return b;
    }

    private DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(29);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(229, 240, 238));
        t.setSelectionBackground(new Color(205, 235, 229));
        t.setGridColor(new Color(232, 239, 238));
        t.setAutoCreateRowSorter(true);
        return t;
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "PharmaCare", JOptionPane.INFORMATION_MESSAGE);
    }

    private String money(BigDecimal n) {
        return (n == null ? BigDecimal.ZERO : n).toPlainString() + " DH";
    }

    private JPanel statCard(String title, String value, String subtitle, Color accent) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent), new EmptyBorder(18, 18, 18, 14)));
        JLabel t = new JLabel(title);
        t.setForeground(new Color(105, 124, 130));
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel v = new JLabel(value);
        v.setForeground(INK);
        v.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel sub = new JLabel(subtitle);
        sub.setForeground(new Color(135, 150, 154));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        p.add(t); p.add(Box.createVerticalStrut(13)); p.add(v); p.add(Box.createVerticalStrut(8)); p.add(sub);
        return p;
    }

    private void showDashboard() {
        JPanel root = pagePanel();
        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 12));
        cards.setOpaque(false);
        try (Connection c = DB.getConnection(); Statement s = c.createStatement()) {
            cards.add(statCard("Médicaments", scalar(s, "SELECT COUNT(*) FROM medicament"), "Références", TEAL));
            cards.add(statCard("Fournisseurs", scalar(s, "SELECT COUNT(*) FROM fournisseur"), "Partenaires", new Color(72, 125, 160)));
            cards.add(statCard("Clients", scalar(s, "SELECT COUNT(*) FROM client"), "Enregistrés", new Color(135, 111, 164)));
            cards.add(statCard("Ventes", scalar(s, "SELECT COUNT(*) FROM vente"), "Transactions", new Color(202, 143, 62)));
            cards.add(statCard("CA total", money(decimal(s, "SELECT COALESCE(SUM(total),0) FROM vente")), "Chiffre d'affaires", new Color(190, 90, 90)));
        } catch (SQLException ex) {
            cards.add(statCard("Base de données", "Erreur", "Vérifiez MySQL", Color.RED));
        }

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 14));
        lower.setOpaque(false);
        lower.add(queryCard("Alertes de stock faible",
            "SELECT nom AS Médicament, stock AS Stock, seuil_alerte AS Seuil FROM medicament WHERE stock <= seuil_alerte ORDER BY stock ASC"));
        lower.add(queryCard("Dernières ventes",
            "SELECT v.id AS Vente, COALESCE(c.nom,'Client comptoir') AS Client, v.date_vente AS Date, v.total AS Total FROM vente v LEFT JOIN client c ON c.id=v.client_id ORDER BY v.id DESC LIMIT 10"));
        root.add(cards, BorderLayout.NORTH);
        root.add(lower, BorderLayout.CENTER);
        setPage("Tableau de bord", root);
    }

    private String scalar(Statement s, String sql) throws SQLException {
        try (ResultSet r = s.executeQuery(sql)) { return r.next() ? r.getString(1) : "0"; }
    }

    private BigDecimal decimal(Statement s, String sql) throws SQLException {
        try (ResultSet r = s.executeQuery(sql)) { return r.next() ? r.getBigDecimal(1) : BigDecimal.ZERO; }
    }

    private JPanel queryCard(String title, String sql) {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel l = new JLabel(title);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        l.setForeground(INK);
        p.add(l, BorderLayout.NORTH);
        try (Connection c = DB.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            ResultSetMetaData md = r.getMetaData();
            DefaultTableModel m = model(columns(md));
            int n = md.getColumnCount();
            while (r.next()) {
                Object[] row = new Object[n];
                for (int i=1;i<=n;i++) row[i-1] = r.getObject(i);
                m.addRow(row);
            }
            p.add(new JScrollPane(table(m)), BorderLayout.CENTER);
        } catch (SQLException ex) {
            p.add(new JLabel("Impossible de charger les données : " + ex.getMessage()), BorderLayout.CENTER);
        }
        return p;
    }

    private String[] columns(ResultSetMetaData md) throws SQLException {
        String[] a = new String[md.getColumnCount()];
        for (int i=1;i<=a.length;i++) a[i-1] = md.getColumnLabel(i);
        return a;
    }

    private void showCrud(String type) {
        String title = switch (type) {
            case "medicament" -> "Gestion des médicaments";
            case "fournisseur" -> "Gestion des fournisseurs";
            default -> "Gestion des clients";
        };
        String[] cols = switch (type) {
            case "medicament" -> new String[]{"ID","Nom","Catégorie","Prix achat","Prix vente","Stock","Seuil","Expiration","Fournisseur ID"};
            case "fournisseur" -> new String[]{"ID","Nom","Téléphone","Email","Adresse"};
            default -> new String[]{"ID","Nom","Téléphone","Email"};
        };
        String query = switch (type) {
            case "medicament" -> "SELECT id,nom,categorie,prix_achat,prix_vente,stock,seuil_alerte,date_expiration,fournisseur_id FROM medicament";
            case "fournisseur" -> "SELECT id,nom,telephone,email,adresse FROM fournisseur";
            default -> "SELECT id,nom,telephone,email FROM client";
        };
        String searchSql = switch (type) {
            case "medicament" -> query + " WHERE nom LIKE ? OR CAST(id AS CHAR) LIKE ? ORDER BY id DESC";
            case "fournisseur" -> query + " WHERE nom LIKE ? OR telephone LIKE ? OR CAST(id AS CHAR) LIKE ? ORDER BY id DESC";
            default -> query + " WHERE nom LIKE ? OR telephone LIKE ? OR CAST(id AS CHAR) LIKE ? ORDER BY id DESC";
        };
        JPanel root = pagePanel();
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JTextField search = new JTextField(22);
        JButton add = actionButton("＋ Ajouter");
        JButton edit = actionButton("Modifier");
        JButton delete = actionButton("Supprimer");
        JButton refresh = actionButton("Actualiser");
        actions.add(new JLabel("Recherche :")); actions.add(search);
        actions.add(add); actions.add(edit); actions.add(delete); actions.add(refresh);

        DefaultTableModel m = model(cols);
        JTable t = table(m);
        JPanel white = new JPanel(new BorderLayout(8, 12));
        white.setBackground(Color.WHITE);
        white.setBorder(new EmptyBorder(15, 15, 15, 15));
        white.add(actions, BorderLayout.NORTH);
        white.add(new JScrollPane(t), BorderLayout.CENTER);

        Runnable load = () -> {
            m.setRowCount(0);
            String term = search.getText().trim();
            try (Connection c = DB.getConnection(); PreparedStatement p = c.prepareStatement(
                term.isEmpty() ? query + " ORDER BY id DESC" : searchSql)) {
                if (!term.isEmpty()) {
                    String like = "%" + term + "%";
                    p.setString(1, like); p.setString(2, like);
                    if (!type.equals("medicament")) p.setString(3, like);
                }
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        Object[] row = new Object[cols.length];
                        for (int i=0;i<cols.length;i++) row[i] = r.getObject(i+1);
                        m.addRow(row);
                    }
                }
            } catch (SQLException ex) { error(ex); }
        };
        search.addActionListener(e -> load.run());
        refresh.addActionListener(e -> load.run());
        add.addActionListener(e -> editEntity(type, null, load));
        edit.addActionListener(e -> {
            int row = selectedModelRow(t);
            if (row < 0) { info("Sélectionnez une ligne."); return; }
            Object[] data = new Object[m.getColumnCount()];
            for (int i=0;i<data.length;i++) data[i] = m.getValueAt(row,i);
            editEntity(type, data, load);
        });
        delete.addActionListener(e -> {
            int row = selectedModelRow(t);
            if (row < 0) { info("Sélectionnez une ligne."); return; }
            int id = Integer.parseInt(m.getValueAt(row,0).toString());
            if (JOptionPane.showConfirmDialog(this, "Confirmer la suppression ?", "Confirmation",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try (Connection c = DB.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM " + type + " WHERE id=?")) {
                p.setInt(1,id); p.executeUpdate(); load.run();
            } catch (SQLException ex) { error(ex); }
        });
        root.add(white, BorderLayout.CENTER);
        load.run();
        setPage(title, root);
    }

    private int selectedModelRow(JTable t) {
        int view = t.getSelectedRow();
        return view < 0 ? -1 : t.convertRowIndexToModel(view);
    }

    private void editEntity(String type, Object[] old, Runnable reload) {
        boolean edit = old != null;
        String[] labels;
        if (type.equals("medicament")) labels = new String[]{"Nom","Catégorie","Prix achat","Prix vente","Stock initial / actuel","Seuil alerte","Date expiration (AAAA-MM-JJ)","ID fournisseur (facultatif)"};
        else if (type.equals("fournisseur")) labels = new String[]{"Nom","Téléphone","Email","Adresse"};
        else labels = new String[]{"Nom","Téléphone","Email"};
        JTextField[] f = new JTextField[labels.length];
        JPanel form = new JPanel(new GridLayout(labels.length,2,8,8));
        for (int i=0;i<labels.length;i++) {
            f[i] = new JTextField(20);
            form.add(new JLabel(labels[i])); form.add(f[i]);
            if (edit) f[i].setText(old[i+1] == null ? "" : old[i+1].toString());
        }
        int result = JOptionPane.showConfirmDialog(this, form, edit ? "Modifier" : "Ajouter",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try (Connection c = DB.getConnection()) {
            String sql;
            if (type.equals("medicament")) {
                sql = edit ? "UPDATE medicament SET nom=?,categorie=?,prix_achat=?,prix_vente=?,stock=?,seuil_alerte=?,date_expiration=?,fournisseur_id=? WHERE id=?"
                    : "INSERT INTO medicament(nom,categorie,prix_achat,prix_vente,stock,seuil_alerte,date_expiration,fournisseur_id) VALUES(?,?,?,?,?,?,?,?)";
            } else if (type.equals("fournisseur")) {
                sql = edit ? "UPDATE fournisseur SET nom=?,telephone=?,email=?,adresse=? WHERE id=?" :
                    "INSERT INTO fournisseur(nom,telephone,email,adresse) VALUES(?,?,?,?)";
            } else {
                sql = edit ? "UPDATE client SET nom=?,telephone=?,email=? WHERE id=?" :
                    "INSERT INTO client(nom,telephone,email) VALUES(?,?,?)";
            }
            try (PreparedStatement p = c.prepareStatement(sql)) {
                int k=1;
                for (int i=0;i<f.length;i++) {
                    String v=f[i].getText().trim();
                    if (type.equals("medicament")) {
                        if (i==2 || i==3) p.setBigDecimal(k++, new BigDecimal(v));
                        else if (i==4 || i==5) p.setInt(k++, Integer.parseInt(v));
                        else if (i==6) {
                            if (v.isEmpty()) p.setNull(k++, Types.DATE);
                            else p.setDate(k++, java.sql.Date.valueOf(LocalDate.parse(v)));
                        } else if (i==7) {
                            if (v.isEmpty()) p.setNull(k++, Types.INTEGER);
                            else p.setInt(k++, Integer.parseInt(v));
                        } else p.setString(k++,v);
                    } else p.setString(k++,v);
                }
                if (edit) p.setInt(k, Integer.parseInt(old[0].toString()));
                p.executeUpdate();
            }
            reload.run();
        } catch (Exception ex) { error(ex); }
    }

    private static class Medicine {
        int id, stock; String name; BigDecimal price;
        Medicine(int id, String name, BigDecimal price, int stock) {
            this.id=id; this.name=name; this.price=price; this.stock=stock;
        }
        public String toString() { return name + " | " + price + " DH | stock: " + stock; }
    }

    private static class CartLine {
        int id, quantity; String name; BigDecimal price;
        CartLine(int id, String name, int quantity, BigDecimal price) {
            this.id=id; this.name=name; this.quantity=quantity; this.price=price;
        }
        BigDecimal subtotal() { return price.multiply(BigDecimal.valueOf(quantity)); }
    }

    private void showSales() {
        JPanel root = pagePanel();
        JPanel form = new JPanel(new GridLayout(2,4,10,10));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16,16,16,16));
        JComboBox<ClientItem> client = new JComboBox<>();
        JComboBox<Medicine> medicine = new JComboBox<>();
        JTextField quantity = new JTextField("1");
        JButton add = actionButton("Ajouter au panier");
        form.add(new JLabel("Client")); form.add(client);
        form.add(new JLabel("Médicament")); form.add(medicine);
        form.add(new JLabel("Quantité")); form.add(quantity);
        form.add(new JLabel("")); form.add(add);

        try (Connection c=DB.getConnection(); Statement s=c.createStatement()) {
            try (ResultSet r=s.executeQuery("SELECT id,nom FROM client ORDER BY nom")) {
                client.addItem(new ClientItem(0,"Client comptoir"));
                while(r.next()) client.addItem(new ClientItem(r.getInt(1),r.getString(2)));
            }
            try (ResultSet r=s.executeQuery("SELECT id,nom,prix_vente,stock FROM medicament WHERE stock>0 ORDER BY nom")) {
                while(r.next()) medicine.addItem(new Medicine(r.getInt(1),r.getString(2),r.getBigDecimal(3),r.getInt(4)));
            }
        } catch(SQLException ex) { error(ex); }

        DefaultTableModel cart = model("ID","Médicament","Quantité","Prix unitaire","Sous-total");
        JTable t=table(cart);
        JLabel totalLabel=new JLabel("Total : 0.00 DH");
        totalLabel.setFont(new Font("SansSerif",Font.BOLD,20)); totalLabel.setForeground(TEAL);
        JButton remove=actionButton("Retirer la ligne");
        JButton save=actionButton("Enregistrer la vente");
        add.addActionListener(e -> {
            Medicine med=(Medicine)medicine.getSelectedItem();
            try {
                if(med==null) throw new IllegalArgumentException("Aucun médicament disponible.");
                int q=Integer.parseInt(quantity.getText().trim());
                if(q<=0) throw new IllegalArgumentException("La quantité doit être positive.");
                int existing=0;
                for(int i=0;i<cart.getRowCount();i++) if(((Number)cart.getValueAt(i,0)).intValue()==med.id) existing+=((Number)cart.getValueAt(i,2)).intValue();
                if(q+existing>med.stock) throw new IllegalArgumentException("Stock insuffisant. Disponible : "+med.stock);
                cart.addRow(new Object[]{med.id,med.name,q,med.price,med.price.multiply(BigDecimal.valueOf(q))});
                updateTotal(cart,totalLabel);
            } catch(Exception ex) { info(ex.getMessage()); }
        });
        remove.addActionListener(e -> {
            int row=selectedModelRow(t);
            if(row>=0) { cart.removeRow(row); updateTotal(cart,totalLabel); }
        });
        save.addActionListener(e -> {
            if(cart.getRowCount()==0) { info("Le panier est vide."); return; }
            try(Connection c=DB.getConnection()) {
                c.setAutoCommit(false);
                try {
                    BigDecimal total=BigDecimal.ZERO;
                    for(int i=0;i<cart.getRowCount();i++) total=total.add((BigDecimal)cart.getValueAt(i,4));
                    ClientItem selected=(ClientItem)client.getSelectedItem();
                    int cid=selected==null?0:selected.id;
                    int saleId;
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO vente(client_id,total) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS)) {
                        if(cid==0) p.setNull(1,Types.INTEGER); else p.setInt(1,cid);
                        p.setBigDecimal(2,total); p.executeUpdate();
                        try(ResultSet keys=p.getGeneratedKeys()) { if(!keys.next()) throw new SQLException("ID de vente introuvable."); saleId=keys.getInt(1); }
                    }
                    for(int i=0;i<cart.getRowCount();i++) {
                        int mid=((Number)cart.getValueAt(i,0)).intValue();
                        int q=((Number)cart.getValueAt(i,2)).intValue();
                        BigDecimal price=(BigDecimal)cart.getValueAt(i,3), sub=(BigDecimal)cart.getValueAt(i,4);
                        try(PreparedStatement p=c.prepareStatement("UPDATE medicament SET stock=stock-? WHERE id=? AND stock>=?")) {
                            p.setInt(1,q); p.setInt(2,mid); p.setInt(3,q);
                            if(p.executeUpdate()!=1) throw new SQLException("Stock insuffisant pour le médicament ID "+mid);
                        }
                        try(PreparedStatement p=c.prepareStatement("INSERT INTO ligne_vente(vente_id,medicament_id,quantite,prix_unitaire,sous_total) VALUES(?,?,?,?,?)")) {
                            p.setInt(1,saleId); p.setInt(2,mid); p.setInt(3,q); p.setBigDecimal(4,price); p.setBigDecimal(5,sub); p.executeUpdate();
                        }
                    }
                    c.commit();
                    info("Vente n° "+saleId+" enregistrée.");
                    showDashboard();
                } catch(Exception ex) { c.rollback(); throw ex; }
                finally { c.setAutoCommit(true); }
            } catch(Exception ex) { error(ex); }
        });
        JPanel bottom=new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT)); buttons.setOpaque(false);
        buttons.add(remove); buttons.add(save);
        bottom.add(buttons,BorderLayout.WEST); bottom.add(totalLabel,BorderLayout.EAST);
        JPanel white=new JPanel(new BorderLayout(10,12)); white.setBackground(Color.WHITE);
        white.setBorder(new EmptyBorder(16,16,16,16));
        white.add(form,BorderLayout.NORTH); white.add(new JScrollPane(t),BorderLayout.CENTER); white.add(bottom,BorderLayout.SOUTH);
        root.add(white,BorderLayout.CENTER);
        setPage("Nouvelle vente",root);
    }

    private static class ClientItem {
        int id; String name;
        ClientItem(int id,String name){this.id=id;this.name=name;}
        public String toString(){return name;}
    }

    private void updateTotal(DefaultTableModel m,JLabel label) {
        BigDecimal total=BigDecimal.ZERO;
        for(int i=0;i<m.getRowCount();i++) total=total.add((BigDecimal)m.getValueAt(i,4));
        label.setText("Total : "+total.toPlainString()+" DH");
    }

    private void showSupply() {
        JPanel root=pagePanel();
        JPanel form=new JPanel(new GridLayout(2,4,10,10));
        form.setBackground(Color.WHITE); form.setBorder(new EmptyBorder(16,16,16,16));
        JComboBox<ClientItem> suppliers=new JComboBox<>();
        JComboBox<Medicine> medicines=new JComboBox<>();
        JTextField qty=new JTextField("1");
        JTextField price=new JTextField("0.00");
        JButton add=actionButton("Ajouter au bon");
        form.add(new JLabel("Fournisseur")); form.add(suppliers);
        form.add(new JLabel("Médicament")); form.add(medicines);
        form.add(new JLabel("Quantité reçue")); form.add(qty);
        form.add(new JLabel("Prix achat unitaire")); form.add(price);
        DefaultTableModel cart=model("ID","Médicament","Quantité","Prix achat","Sous-total");
        JTable t=table(cart);
        JLabel totalLabel=new JLabel("Total : 0.00 DH");
        totalLabel.setFont(new Font("SansSerif",Font.BOLD,20)); totalLabel.setForeground(TEAL);
        try(Connection c=DB.getConnection(); Statement s=c.createStatement()) {
            try(ResultSet r=s.executeQuery("SELECT id,nom FROM fournisseur ORDER BY nom")) {
                while(r.next()) suppliers.addItem(new ClientItem(r.getInt(1),r.getString(2)));
            }
            try(ResultSet r=s.executeQuery("SELECT id,nom,prix_achat,stock FROM medicament ORDER BY nom")) {
                while(r.next()) medicines.addItem(new Medicine(r.getInt(1),r.getString(2),r.getBigDecimal(3),r.getInt(4)));
            }
        } catch(SQLException ex) { error(ex); }
        add.addActionListener(e -> {
            Medicine med=(Medicine)medicines.getSelectedItem();
            try {
                if(med==null) throw new IllegalArgumentException("Aucun médicament.");
                int q=Integer.parseInt(qty.getText().trim());
                BigDecimal p=new BigDecimal(price.getText().trim());
                if(q<=0 || p.signum()<0) throw new IllegalArgumentException("Quantité ou prix invalide.");
                cart.addRow(new Object[]{med.id,med.name,q,p,p.multiply(BigDecimal.valueOf(q))});
                updateTotal(cart,totalLabel);
            } catch(Exception ex) { info(ex.getMessage()); }
        });
        JButton remove=actionButton("Retirer la ligne");
        JButton save=actionButton("Enregistrer réception");
        remove.addActionListener(e -> {int row=selectedModelRow(t); if(row>=0){cart.removeRow(row);updateTotal(cart,totalLabel);}});
        save.addActionListener(e -> {
            ClientItem supplier=(ClientItem)suppliers.getSelectedItem();
            if(supplier==null){info("Ajoutez d'abord un fournisseur.");return;}
            if(cart.getRowCount()==0){info("Le bon est vide.");return;}
            try(Connection c=DB.getConnection()) {
                c.setAutoCommit(false);
                try {
                    BigDecimal total=BigDecimal.ZERO;
                    for(int i=0;i<cart.getRowCount();i++) total=total.add((BigDecimal)cart.getValueAt(i,4));
                    int approId;
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO approvisionnement(fournisseur_id,total) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS)) {
                        p.setInt(1,supplier.id); p.setBigDecimal(2,total); p.executeUpdate();
                        try(ResultSet keys=p.getGeneratedKeys()){if(!keys.next())throw new SQLException("ID approvisionnement introuvable.");approId=keys.getInt(1);}
                    }
                    for(int i=0;i<cart.getRowCount();i++) {
                        int mid=((Number)cart.getValueAt(i,0)).intValue(), q=((Number)cart.getValueAt(i,2)).intValue();
                        BigDecimal p=(BigDecimal)cart.getValueAt(i,3), sub=(BigDecimal)cart.getValueAt(i,4);
                        try(PreparedStatement st=c.prepareStatement("UPDATE medicament SET stock=stock+?, prix_achat=? WHERE id=?")) {
                            st.setInt(1,q); st.setBigDecimal(2,p); st.setInt(3,mid); st.executeUpdate();
                        }
                        try(PreparedStatement st=c.prepareStatement("INSERT INTO ligne_approvisionnement(approvisionnement_id,medicament_id,quantite,prix_unitaire,sous_total) VALUES(?,?,?,?,?)")) {
                            st.setInt(1,approId); st.setInt(2,mid); st.setInt(3,q); st.setBigDecimal(4,p); st.setBigDecimal(5,sub); st.executeUpdate();
                        }
                    }
                    c.commit(); info("Approvisionnement n° "+approId+" enregistré. Stock mis à jour."); showDashboard();
                } catch(Exception ex) {c.rollback();throw ex;}
                finally {c.setAutoCommit(true);}
            } catch(Exception ex) {error(ex);}
        });
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT)); buttons.setOpaque(false); buttons.add(add);buttons.add(remove);buttons.add(save);
        JPanel south=new JPanel(new BorderLayout());south.setOpaque(false);south.add(buttons,BorderLayout.WEST);south.add(totalLabel,BorderLayout.EAST);
        JPanel white=new JPanel(new BorderLayout(10,12));white.setBackground(Color.WHITE);white.setBorder(new EmptyBorder(16,16,16,16));
        white.add(form,BorderLayout.NORTH);white.add(new JScrollPane(t),BorderLayout.CENTER);white.add(south,BorderLayout.SOUTH);
        root.add(white,BorderLayout.CENTER);setPage("Approvisionnements",root);
    }

    private void showSalesHistory() {
        JPanel root=pagePanel();
        DefaultTableModel m=model("ID Vente","Client","Date","Total (DH)");
        JTable t=table(m);
        JButton refresh=actionButton("Actualiser");
        JButton detail=actionButton("Voir le détail");
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);actions.add(refresh);actions.add(detail);
        JPanel white=new JPanel(new BorderLayout(8,12));white.setBackground(Color.WHITE);white.setBorder(new EmptyBorder(16,16,16,16));
        white.add(actions,BorderLayout.NORTH);white.add(new JScrollPane(t),BorderLayout.CENTER);
        Runnable load=()->{
            m.setRowCount(0);
            String sql="SELECT v.id,COALESCE(c.nom,'Client comptoir'),v.date_vente,v.total FROM vente v LEFT JOIN client c ON c.id=v.client_id ORDER BY v.id DESC";
            try(Connection c=DB.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){
                while(r.next())m.addRow(new Object[]{r.getInt(1),r.getString(2),r.getTimestamp(3),r.getBigDecimal(4)});
            }catch(SQLException ex){error(ex);}
        };
        Runnable showDetail=()->{
            int row=selectedModelRow(t);if(row<0){info("Sélectionnez une vente.");return;}
            int id=((Number)m.getValueAt(row,0)).intValue();
            DefaultTableModel dm=model("Médicament","Quantité","Prix unitaire","Sous-total");
            String sql="SELECT m.nom,l.quantite,l.prix_unitaire,l.sous_total FROM ligne_vente l JOIN medicament m ON m.id=l.medicament_id WHERE l.vente_id=?";
            try(Connection c=DB.getConnection();PreparedStatement p=c.prepareStatement(sql)){
                p.setInt(1,id);try(ResultSet r=p.executeQuery()){while(r.next())dm.addRow(new Object[]{r.getString(1),r.getInt(2),r.getBigDecimal(3),r.getBigDecimal(4)});}
                JOptionPane.showMessageDialog(this,new JScrollPane(table(dm)),"Détail de la vente n° "+id,JOptionPane.INFORMATION_MESSAGE);
            }catch(SQLException ex){error(ex);}
        };
        refresh.addActionListener(e->load.run());detail.addActionListener(e->showDetail.run());
        t.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2)showDetail.run();}});
        root.add(white,BorderLayout.CENTER);load.run();setPage("Historique des ventes",root);
    }
}
