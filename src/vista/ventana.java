package vista;

import controlador.logica_ventana;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.TableRowSorter;
import modelo.ContactoTableModel;


public class ventana extends JFrame {

    // --- Componentes de la UI ---
    public JPanel contentPane;
    public JTextField txt_nombres, txt_telefono, txt_email, txt_buscar;
    public JCheckBox chb_favorito;
    public JComboBox<String> cmb_categoria;
    public JButton btn_add, btn_modificar, btn_eliminar, btn_exportar;
    public JProgressBar progressBar;
    public JTable tablaContactos;
    public JScrollPane scrLista;
    private JTabbedPane tabbedPane;
    private JPanel panelContactos, panelEstadisticas;
    private JLabel lbl_titulo, lbl_nombres, lbl_telefono, lbl_email, lbl_buscar;

    private ContactoTableModel modeloTabla;
    private TableRowSorter<ContactoTableModel> sorter;
    private ResourceBundle messages;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        EventQueue.invokeLater(() -> {
            try {
                ventana frame = new ventana();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public ventana() {
        setLocale("es", "ES"); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 900, 700);
        setMinimumSize(new Dimension(850, 650));
        
        // El orden es importante:
        crearComponentes();       // 1. Crear los objetos
        configurarLayouts();      // 2. Colocarlos en la pantalla
        aplicarEstilos();         // 3. Darles estilo
        actualizarTextosUI();     // 4. Ponerles el texto del idioma correcto
        
        new logica_ventana(this, messages);
    }

    // =========================================================================
    //               AQUÍ ESTÁ LA FUNCIÓN QUE FALTABA
    // =========================================================================
    /**
     * Carga un icono desde una ruta y lo redimensiona.
     * @param ruta La ruta del recurso (ej. "/recursos/iconos/add.png").
     * @param ancho El ancho deseado.
     * @param alto El alto deseado.
     * @return Un ImageIcon redimensionado, o null si la ruta no es válida.
     */
    private ImageIcon crearIconoEscalado(String ruta, int ancho, int alto) {
        java.net.URL imgURL = getClass().getResource(ruta);
        if (imgURL != null) {
            ImageIcon originalIcon = new ImageIcon(imgURL);
            Image originalImage = originalIcon.getImage();
            Image resizedImage = originalImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            return new ImageIcon(resizedImage);
        } else {
            System.err.println("Advertencia: No se pudo encontrar el recurso: " + ruta);
            return null;
        }
    }
    // =========================================================================

    private void crearComponentes() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuIdioma = new JMenu();
        JMenuItem itemEs = new JMenuItem();
        JMenuItem itemEn = new JMenuItem();
        JMenuItem itemFr = new JMenuItem();
        itemEs.addActionListener(e -> cambiarIdioma("es", "ES"));
        itemEn.addActionListener(e -> cambiarIdioma("en", "US"));
        itemFr.addActionListener(e -> cambiarIdioma("fr", "FR"));
        menuIdioma.add(itemEs); menuIdioma.add(itemEn); menuIdioma.add(itemFr);
        menuBar.add(menuIdioma);
        setJMenuBar(menuBar);

        contentPane = new JPanel(new BorderLayout());
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        panelContactos = new JPanel();
        panelEstadisticas = new JPanel();
        lbl_titulo = new JLabel(); lbl_nombres = new JLabel();
        lbl_telefono = new JLabel(); lbl_email = new JLabel(); lbl_buscar = new JLabel();
        txt_nombres = new JTextField(20); txt_telefono = new JTextField(20);
        txt_email = new JTextField(20); txt_buscar = new JTextField(30);
        chb_favorito = new JCheckBox();
        cmb_categoria = new JComboBox<>();

        // --- Usando la función crearIconoEscalado ---
        int iconSize = 20;
        
        btn_add = new JButton();
        ImageIcon addIcon = crearIconoEscalado("/recursos/iconos/add.png", iconSize, iconSize);
        if (addIcon != null) btn_add.setIcon(addIcon);
        
        btn_modificar = new JButton();
        ImageIcon modifyIcon = crearIconoEscalado("/recursos/iconos/edit.png", iconSize, iconSize);
        if (modifyIcon != null) btn_modificar.setIcon(modifyIcon);

        btn_eliminar = new JButton();
        ImageIcon deleteIcon = crearIconoEscalado("/recursos/iconos/delete.png", iconSize, iconSize);
        if (deleteIcon != null) btn_eliminar.setIcon(deleteIcon);

        btn_exportar = new JButton();
        ImageIcon exportIcon = crearIconoEscalado("/recursos/iconos/export.png", iconSize, iconSize);
        if (exportIcon != null) btn_exportar.setIcon(exportIcon);

        modeloTabla = new ContactoTableModel(messages);
        tablaContactos = new JTable(modeloTabla);
        sorter = new TableRowSorter<>(modeloTabla);
        tablaContactos.setRowSorter(sorter);
        scrLista = new JScrollPane(tablaContactos);
        progressBar = new JProgressBar();
    }
    
    // (A partir de aquí, el resto de métodos ya los tenías bien, pero los incluyo
    // para que sea un solo bloque de copiar y pegar y no haya lugar a error)

    private void aplicarEstilos() {
        Color azulPrincipal = new Color(23, 107, 135);
        Color textoClaro = Color.WHITE;
        Color verdeAgregar = new Color(40, 167, 69);
        Color azulModificar = new Color(0, 123, 255);
        Color rojoEliminar = new Color(220, 53, 69);
        Color grisExportar = new Color(108, 117, 125);
        Font fontTitulo = new Font("Segoe UI", Font.BOLD, 24);
        Font fontEtiqueta = new Font("Segoe UI", Font.BOLD, 14);
        Font fontNormal = new Font("Segoe UI", Font.PLAIN, 14);
        contentPane.setBackground(azulPrincipal);
        panelContactos.setBackground(Color.WHITE);
        panelContactos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        lbl_titulo.setFont(fontTitulo);
        lbl_titulo.setHorizontalAlignment(JLabel.LEFT);
        lbl_nombres.setFont(fontEtiqueta);
        lbl_telefono.setFont(fontEtiqueta);
        lbl_email.setFont(fontEtiqueta);
        lbl_buscar.setFont(fontEtiqueta);
        txt_nombres.setFont(fontNormal);
        txt_telefono.setFont(fontNormal);
        txt_email.setFont(fontNormal);
        txt_buscar.setFont(fontNormal);
        txt_nombres.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        txt_telefono.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        txt_email.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        txt_buscar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        chb_favorito.setFont(fontNormal);
        cmb_categoria.setFont(fontNormal);
        JButton[] botones = {btn_add, btn_modificar, btn_eliminar, btn_exportar};
        for (JButton btn : botones) {
            btn.setForeground(textoClaro);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setPreferredSize(new Dimension(130, 40));
            btn.setHorizontalTextPosition(JButton.RIGHT);
            btn.setOpaque(true);
        }
        btn_add.setBackground(verdeAgregar);
        btn_modificar.setBackground(azulModificar);
        btn_eliminar.setBackground(rojoEliminar);
        btn_exportar.setBackground(grisExportar);
        tablaContactos.setFont(fontNormal);
        tablaContactos.setRowHeight(25);
        tablaContactos.getTableHeader().setFont(fontEtiqueta);
        tablaContactos.getTableHeader().setBackground(azulPrincipal);
        tablaContactos.getTableHeader().setForeground(textoClaro);
        tablaContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrLista.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
    }
    
    private void setLocale(String language, String country) {
        Locale currentLocale = new Locale(language, country);
        messages = ResourceBundle.getBundle("recursos.i18n.messages", currentLocale);
        if (modeloTabla != null) {
            modeloTabla.setResourceBundle(messages);
        }
    }

    private void configurarLayouts() {
        setContentPane(contentPane);
        contentPane.add(tabbedPane, BorderLayout.CENTER);
        tabbedPane.addTab(null, panelContactos);
        tabbedPane.addTab(null, panelEstadisticas);
        panelContactos.setLayout(new BorderLayout(15, 15));
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.add(lbl_titulo, BorderLayout.NORTH);
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0; panelFormulario.add(lbl_nombres, gbc);
        gbc.gridx = 1; gbc.gridy = 0; panelFormulario.add(txt_nombres, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panelFormulario.add(lbl_telefono, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panelFormulario.add(txt_telefono, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panelFormulario.add(lbl_email, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panelFormulario.add(txt_email, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panelFormulario.add(chb_favorito, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panelFormulario.add(cmb_categoria, gbc);
        panelSuperior.add(panelFormulario, BorderLayout.WEST);
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBotones.add(btn_add); panelBotones.add(btn_modificar);
        panelBotones.add(btn_eliminar); panelBotones.add(btn_exportar);
        panelSuperior.add(panelBotones, BorderLayout.CENTER);
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(lbl_buscar); panelBusqueda.add(txt_buscar);
        panelInferior.add(panelBusqueda, BorderLayout.NORTH);
        panelInferior.add(progressBar, BorderLayout.SOUTH);
        panelContactos.add(panelSuperior, BorderLayout.NORTH);
        panelContactos.add(scrLista, BorderLayout.CENTER);
        panelContactos.add(panelInferior, BorderLayout.SOUTH);
    }
    
    private void actualizarTextosUI() {
        setTitle(messages.getString("app.title"));
        tabbedPane.setTitleAt(0, messages.getString("tab.contacts"));
        tabbedPane.setTitleAt(1, messages.getString("tab.stats"));
        JMenuBar menuBar = getJMenuBar();
        JMenu menuIdioma = menuBar.getMenu(0);
        menuIdioma.setText(messages.getString("menu.language"));
        menuIdioma.getItem(0).setText(messages.getString("menu.language.es"));
        menuIdioma.getItem(1).setText(messages.getString("menu.language.en"));
        menuIdioma.getItem(2).setText(messages.getString("menu.language.fr"));
        lbl_titulo.setText(messages.getString("panel.title"));
        lbl_nombres.setText(messages.getString("label.names"));
        lbl_telefono.setText(messages.getString("label.phone"));
        lbl_email.setText(messages.getString("label.email"));
        chb_favorito.setText(messages.getString("label.favorite"));
        lbl_buscar.setText(messages.getString("label.search"));
        btn_add.setText(messages.getString("button.add"));
        btn_modificar.setText(messages.getString("button.modify"));
        btn_eliminar.setText(messages.getString("button.delete"));
        btn_exportar.setText(messages.getString("button.export"));
        cmb_categoria.removeAllItems();
        cmb_categoria.addItem(messages.getString("category.choose"));
        cmb_categoria.addItem(messages.getString("category.family"));
        cmb_categoria.addItem(messages.getString("category.friends"));
        cmb_categoria.addItem(messages.getString("category.work"));
        modeloTabla.fireTableStructureChanged();
    }
    
    private void cambiarIdioma(String language, String country) {
        setLocale(language, country);
        actualizarTextosUI();
        new logica_ventana(this, messages); 
    }

    public ContactoTableModel getModeloTabla() { return modeloTabla; }
    public TableRowSorter<ContactoTableModel> getSorter() { return sorter; }
    public JProgressBar getProgressBar() { return progressBar; }
}