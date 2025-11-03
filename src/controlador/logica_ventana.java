package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;
import modelo.ContactoTableModel;
import modelo.persona;
import modelo.personaDAO;
import vista.ventana;

public class logica_ventana implements ActionListener, ListSelectionListener, ItemListener {
    private ventana delegado;
    private String nombres, email, telefono, categoria = "";
    private persona persona;
    private List<persona> contactos;
    private boolean favorito = false;
    private ContactoTableModel modeloTabla;
    private TableRowSorter<ContactoTableModel> sorter;
    private ResourceBundle messages; // Para mensajes internacionalizados

    public logica_ventana(ventana delegado, ResourceBundle messages) {
        this.delegado = delegado;
        this.messages = messages; // Recibe el bundle de idiomas
        this.modeloTabla = delegado.getModeloTabla();
        this.sorter = delegado.getSorter();

        iniciarCargaDeContactos();

        // --- REGISTRO DE EVENTOS (LISTENERS) ---
        // (El código de los listeners no cambia)
        this.delegado.btn_add.addActionListener(this);
        this.delegado.btn_eliminar.addActionListener(this);
        this.delegado.btn_modificar.addActionListener(this);
        this.delegado.tablaContactos.getSelectionModel().addListSelectionListener(this);
        this.delegado.cmb_categoria.addItemListener(this);
        this.delegado.chb_favorito.addItemListener(this);
        this.delegado.btn_exportar.addActionListener(this);
        this.delegado.txt_buscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarTabla(); }
            public void removeUpdate(DocumentEvent e) { filtrarTabla(); }
            public void changedUpdate(DocumentEvent e) { filtrarTabla(); }
        });
    }

    private void incializacionCampos() {
        nombres = delegado.txt_nombres.getText();
        email = delegado.txt_email.getText();
        telefono = delegado.txt_telefono.getText();
    }

    private void iniciarCargaDeContactos() {
        delegado.getProgressBar().setVisible(true);
        delegado.btn_add.setEnabled(false);
        // ... deshabilitar otros botones ...
        CargadorContactos worker = new CargadorContactos();
        worker.execute();
    }

    private void limpiarCampos() {
        delegado.txt_nombres.setText("");
        delegado.txt_telefono.setText("");
        delegado.txt_email.setText("");
        categoria = "";
        favorito = false;
        delegado.chb_favorito.setSelected(favorito);
        delegado.cmb_categoria.setSelectedIndex(0);
        incializacionCampos();
        iniciarCargaDeContactos();
        delegado.tablaContactos.clearSelection();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        incializacionCampos();

        if (e.getSource() == delegado.btn_add) {
            if (!nombres.isEmpty() && !telefono.isEmpty() && !email.isEmpty()) {
                if (delegado.cmb_categoria.getSelectedIndex() != 0) {
                    persona = new persona(nombres, telefono, email, categoria, favorito);
                    new personaDAO(persona).escribirArchivo();
                    limpiarCampos();
                    JOptionPane.showMessageDialog(delegado, messages.getString("msg.contact.registered"));
                } else {
                    JOptionPane.showMessageDialog(delegado, messages.getString("msg.error.chooseCategory"));
                }
            } else {
                JOptionPane.showMessageDialog(delegado, messages.getString("msg.error.fillFields"));
            }
        } else if (e.getSource() == delegado.btn_exportar) {
            exportarACSV();
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            int selectedRow = delegado.tablaContactos.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = delegado.tablaContactos.convertRowIndexToModel(selectedRow);
                cargarContacto(modelRow);
            }
        }
    }

    private void cargarContacto(int rowIndex) {
        persona p = modeloTabla.getPersonaAt(rowIndex);
        delegado.txt_nombres.setText(p.getNombre());
        delegado.txt_telefono.setText(p.getTelefono());
        delegado.txt_email.setText(p.getEmail());
        delegado.chb_favorito.setSelected(p.isFavorito());
        delegado.cmb_categoria.setSelectedItem(p.getCategoria());
    }

    private void filtrarTabla() {
        String texto = delegado.txt_buscar.getText();
        if (texto.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            RowFilter<ContactoTableModel, Object> rf = RowFilter.regexFilter("(?i)" + texto);
            sorter.setRowFilter(rf);
        }
    }

    private void exportarACSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar como archivo CSV");
        int userSelection = fileChooser.showSaveDialog(delegado);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File archivoParaGuardar = fileChooser.getSelectedFile();
            if (!archivoParaGuardar.getAbsolutePath().endsWith(".csv")) {
                archivoParaGuardar = new File(archivoParaGuardar.getAbsolutePath() + ".csv");
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoParaGuardar))) {
                for (int i = 0; i < delegado.tablaContactos.getColumnCount(); i++) {
                    bw.write(delegado.tablaContactos.getColumnName(i) + ";");
                }
                bw.newLine();

                for (int i = 0; i < delegado.tablaContactos.getRowCount(); i++) {
                    for (int j = 0; j < delegado.tablaContactos.getColumnCount(); j++) {
                        Object valor = delegado.tablaContactos.getValueAt(i, j);
                        bw.write((valor == null ? "" : valor.toString()) + ";");
                    }
                    bw.newLine();
                }

                JOptionPane.showMessageDialog(delegado, messages.getString("msg.export.success"), "Éxito", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(delegado, messages.getString("msg.export.error") + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getSource() == delegado.cmb_categoria) {
            if (delegado.cmb_categoria.getSelectedItem() != null) {
                categoria = delegado.cmb_categoria.getSelectedItem().toString();
            }
        } else if (e.getSource() == delegado.chb_favorito) {
            favorito = delegado.chb_favorito.isSelected();
        }
    }
    
    private class CargadorContactos extends SwingWorker<List<persona>, Void> {
        @Override
        protected List<persona> doInBackground() throws Exception {
            List<persona> contactosLeidos = new personaDAO(new persona()).leerArchivo();
            // Thread.sleep(2000); // Simulación de carga larga
            return contactosLeidos;
        }

        @Override
        protected void done() {
            try {
                contactos = get();
                if (!contactos.isEmpty() && contactos.get(0).getNombre().equalsIgnoreCase("NOMBRE")) {
                    contactos.remove(0);
                }
                modeloTabla.setContactos(contactos);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(delegado, messages.getString("msg.loading.error"), "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                delegado.getProgressBar().setVisible(false);
                delegado.btn_add.setEnabled(true);
                delegado.btn_modificar.setEnabled(true);
                delegado.btn_eliminar.setEnabled(true);
                delegado.btn_exportar.setEnabled(true);
                delegado.tablaContactos.setEnabled(true);
            }
        }
    }
}