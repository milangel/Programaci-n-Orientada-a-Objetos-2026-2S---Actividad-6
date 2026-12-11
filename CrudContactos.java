import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class CrudContactos extends JFrame {

    private JTextField txtNombre;
    private JTextField txtNumero;
    private JTextArea areaContactos;
    private final String ARCHIVO = "friendsContact.txt";

    public CrudContactos() {
        setTitle("Actividad 6 - Gestión de Contactos (CRUD Java)");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // --- Panel Superior: Título ---
        JLabel lblTitulo = new JLabel("Gestión de Contactos - Archivos de Texto", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // --- Panel Central: Formulario y Botones ---
        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));

        // Campos de texto
        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
        panelCampos.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(new JLabel("Número:"));
        txtNumero = new JTextField();
        panelCampos.add(txtNumero);
        panelCentro.add(panelCampos);

        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        // Botones CRUD (1.25 cada uno)
        JPanel panelBotones = new JPanel(new GridLayout(1, 4, 8, 0));
        JButton btnCreate = new JButton("Create");
        JButton btnRead = new JButton("Read");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        btnCreate.setBackground(new Color(46, 125, 50));
        btnCreate.setForeground(Color.WHITE);
        btnRead.setBackground(new Color(21, 101, 192));
        btnRead.setForeground(Color.WHITE);
        btnUpdate.setBackground(new Color(239, 108, 0));
        btnUpdate.setForeground(Color.WHITE);
        btnDelete.setBackground(new Color(198, 40, 40));
        btnDelete.setForeground(Color.WHITE);

        panelBotones.add(btnCreate);
        panelBotones.add(btnRead);
        panelBotones.add(btnUpdate);
        panelBotones.add(btnDelete);
        panelCentro.add(panelBotones);

        panelCentro.add(Box.createRigidArea(new Dimension(0, 15)));

        // Área de visualización de registros
        JLabel lblLista = new JLabel("Registros almacenados en friendsContact.txt:");
        lblLista.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelCentro.add(lblLista);

        areaContactos = new JTextArea(8, 35);
        areaContactos.setEditable(false);
        areaContactos.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(areaContactos);
        panelCentro.add(scroll);

        add(panelCentro, BorderLayout.CENTER);

        // --- Panel Inferior: Botón Limpiar ---
        JPanel panelSur = new JPanel();
        JButton btnLimpiar = new JButton("Limpiar Campos");
        panelSur.add(btnLimpiar);
        add(panelSur, BorderLayout.SOUTH);

        // --- Eventos de los botones ---
        btnCreate.addActionListener(e -> crearContacto());
        btnRead.addActionListener(e -> leerContactos());
        btnUpdate.addActionListener(e -> actualizarContacto());
        btnDelete.addActionListener(e -> eliminarContacto());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        // Cargar registros iniciales al abrir
        cargarListaVisual();
    }

    // --- OPERACIÓN 1: CREATE (Valor 1.25) ---
    private void crearContacto() {
        String newName = txtNombre.getText().trim();
        String numStr = txtNumero.getText().trim();

        if (newName.isEmpty() || numStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese Nombre y Número.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long newNumber;
        try {
            newNumber = Long.parseLong(numStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El número debe ser un valor numérico válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            File file = new File(ARCHIVO);
            if (!file.exists()) {
                file.createNewFile();
            }

            RandomAccessFile raf = new RandomAccessFile(file, "rw");
            boolean found = false;

            while (raf.getFilePointer() < raf.length()) {
                String line = raf.readLine();
                String[] lineSplit = line.split("!");
                if (lineSplit.length == 2) {
                    String name = lineSplit[0];
                    long number = Long.parseLong(lineSplit[1]);

                    if (name.equalsIgnoreCase(newName) || number == newNumber) {
                        found = true;
                        break;
                    }
                }
            }

            if (!found) {
                String nameNumberString = newName + "!" + String.valueOf(newNumber);
                raf.writeBytes(nameNumberString);
                raf.writeBytes(System.lineSeparator());
                JOptionPane.showMessageDialog(this, "Contacto agregado exitosamente (Create).");
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this, "El contacto o el número ya existen.", "Duplicado", JOptionPane.ERROR_MESSAGE);
            }
            raf.close();
            cargarListaVisual();

        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Error de archivo: " + ioe.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- OPERACIÓN 2: READ (Valor 1.25) ---
    private void leerContactos() {
        String searchName = txtNombre.getText().trim();
        cargarListaVisual();

        if (searchName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lista actualizada desde friendsContact.txt (Read).");
            return;
        }

        try {
            File file = new File(ARCHIVO);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "El archivo aún no existe.");
                return;
            }

            RandomAccessFile raf = new RandomAccessFile(file, "r");
            boolean found = false;

            while (raf.getFilePointer() < raf.length()) {
                String line = raf.readLine();
                String[] lineSplit = line.split("!");
                if (lineSplit.length == 2 && lineSplit[0].equalsIgnoreCase(searchName)) {
                    txtNumero.setText(lineSplit[1]);
                    JOptionPane.showMessageDialog(this, "Contacto encontrado:\nNombre: " + lineSplit[0] + "\nNúmero: " + lineSplit[1]);
                    found = true;
                    break;
                }
            }

            if (!found) {
                JOptionPane.showMessageDialog(this, "No se encontró el contacto: " + searchName, "Read", JOptionPane.INFORMATION_MESSAGE);
            }
            raf.close();

        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Error de archivo: " + ioe.getMessage());
        }
    }

    // --- OPERACIÓN 3: UPDATE (Valor 1.25) ---
    private void actualizarContacto() {
        String targetName = txtNombre.getText().trim();
        String numStr = txtNumero.getText().trim();

        if (targetName.isEmpty() || numStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el Nombre a actualizar y el nuevo Número.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long newNumber;
        try {
            newNumber = Long.parseLong(numStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El número debe ser válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            File file = new File(ARCHIVO);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "No hay registros para actualizar.");
                return;
            }

            RandomAccessFile raf = new RandomAccessFile(file, "rw");
            boolean found = false;

            while (raf.getFilePointer() < raf.length()) {
                String line = raf.readLine();
                String[] lineSplit = line.split("!");
                if (lineSplit.length == 2 && lineSplit[0].equalsIgnoreCase(targetName)) {
                    found = true;
                    break;
                }
            }

            if (found) {
                File tmpFile = new File("temp.txt");
                RandomAccessFile tmpraf = new RandomAccessFile(tmpFile, "rw");
                raf.seek(0);

                while (raf.getFilePointer() < raf.length()) {
                    String line = raf.readLine();
                    int index = line.indexOf('!');
                    String name = line.substring(0, index);

                    if (name.equalsIgnoreCase(targetName)) {
                        line = name + "!" + String.valueOf(newNumber);
                    }
                    tmpraf.writeBytes(line);
                    tmpraf.writeBytes(System.lineSeparator());
                }

                raf.seek(0);
                tmpraf.seek(0);

                while (tmpraf.getFilePointer() < tmpraf.length()) {
                    raf.writeBytes(tmpraf.readLine());
                    raf.writeBytes(System.lineSeparator());
                }

                raf.setLength(tmpraf.length());
                tmpraf.close();
                raf.close();
                tmpFile.delete();

                JOptionPane.showMessageDialog(this, "Contacto actualizado exitosamente (Update).");
                limpiarCampos();
                cargarListaVisual();
            } else {
                raf.close();
                JOptionPane.showMessageDialog(this, "El contacto no existe.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Error de archivo: " + ioe.getMessage());
        }
    }

    // --- OPERACIÓN 4: DELETE (Valor 1.25) ---
    private void eliminarContacto() {
        String targetName = txtNombre.getText().trim();

        if (targetName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el Nombre del contacto a eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            File file = new File(ARCHIVO);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "No hay registros para eliminar.");
                return;
            }

            RandomAccessFile raf = new RandomAccessFile(file, "rw");
            boolean found = false;

            while (raf.getFilePointer() < raf.length()) {
                String line = raf.readLine();
                String[] lineSplit = line.split("!");
                if (lineSplit.length == 2 && lineSplit[0].equalsIgnoreCase(targetName)) {
                    found = true;
                    break;
                }
            }

            if (found) {
                File tmpFile = new File("temp.txt");
                RandomAccessFile tmpraf = new RandomAccessFile(tmpFile, "rw");
                raf.seek(0);

                while (raf.getFilePointer() < raf.length()) {
                    String line = raf.readLine();
                    int index = line.indexOf('!');
                    String name = line.substring(0, index);

                    if (name.equalsIgnoreCase(targetName)) {
                        continue;
                    }
                    tmpraf.writeBytes(line);
                    tmpraf.writeBytes(System.lineSeparator());
                }

                raf.seek(0);
                tmpraf.seek(0);

                while (tmpraf.getFilePointer() < tmpraf.length()) {
                    raf.writeBytes(tmpraf.readLine());
                    raf.writeBytes(System.lineSeparator());
                }

                raf.setLength(tmpraf.length());
                tmpraf.close();
                raf.close();
                tmpFile.delete();

                JOptionPane.showMessageDialog(this, "Contacto eliminado exitosamente (Delete).");
                limpiarCampos();
                cargarListaVisual();
            } else {
                raf.close();
                JOptionPane.showMessageDialog(this, "El contacto no existe.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Error de archivo: " + ioe.getMessage());
        }
    }

    private void cargarListaVisual() {
        areaContactos.setText("");
        try {
            File file = new File(ARCHIVO);
            if (!file.exists()) return;

            RandomAccessFile raf = new RandomAccessFile(file, "r");
            while (raf.getFilePointer() < raf.length()) {
                String line = raf.readLine();
                if (line != null && !line.trim().isEmpty()) {
                    areaContactos.append(line.replace("!", "  --->  ") + "\n");
                }
            }
            raf.close();
        } catch (IOException ignored) {
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtNumero.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CrudContactos().setVisible(true);
        });
    }
}