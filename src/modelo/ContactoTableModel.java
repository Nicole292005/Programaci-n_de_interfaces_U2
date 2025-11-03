package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.table.AbstractTableModel;

public class ContactoTableModel extends AbstractTableModel {

    private String[] columnasKeys = {"table.header.name", "table.header.phone", "table.header.email", "table.header.category", "table.header.favorite"};
    private List<persona> contactos;
    private ResourceBundle messages;

    public ContactoTableModel(ResourceBundle messages) {
        this.messages = messages;
        this.contactos = new ArrayList<>();
    }

    public void setResourceBundle(ResourceBundle messages) {
        this.messages = messages;
        fireTableStructureChanged(); // Notifica a la tabla que las cabeceras han cambiado
    }

    @Override
    public int getRowCount() {
        return contactos.size();
    }

    @Override
    public int getColumnCount() {
        return columnasKeys.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return messages.getString(columnasKeys[columnIndex]);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        persona contacto = contactos.get(rowIndex);
        switch (columnIndex) {
            case 0: return contacto.getNombre();
            case 1: return contacto.getTelefono();
            case 2: return contacto.getEmail();
            case 3: return contacto.getCategoria();
            case 4: return contacto.isFavorito();
            default: return null;
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 4) {
            return Boolean.class; // Para que la columna "Favorito" muestre un checkbox
        }
        return String.class;
    }

    public void setContactos(List<persona> contactos) {
        this.contactos = contactos;
        fireTableDataChanged();
    }

    public persona getPersonaAt(int rowIndex) {
        return contactos.get(rowIndex);
    }
}