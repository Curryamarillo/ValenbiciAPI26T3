package es.gva.edu.iesjuandegaray.bicis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConexionBDD extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textFieldNEstaciones;

    // Declaramos la conexion a mysql
    private static Connection con;
    private static Statement s;

    private static DatosJSon dJSon;
    private static int numEst = 3;

    private static final String driver = "com.mysql.cj.jdbc.Driver";
    private static final String user   = "root";
    private static final String pass   = "telmita";
    private static final String url    = "jdbc:mysql://localhost:3306/valenbicibd";

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ConexionBDD frame = new ConexionBDD();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public ConexionBDD() {
        dJSon = new DatosJSon(numEst);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 450, 379);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JTextArea textAreaDatos = new JTextArea();

        JScrollPane scrollPane = new JScrollPane(textAreaDatos); // Se añade automáticamente la línea, pero le pasaras el textArea como parámetro
        scrollPane.setBounds(179, 64, 215, 107); // Se añade automáticamente
        // Solo barra vertical (opcional), añades estas dos líneas
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        contentPane.add(scrollPane); // Se añade automáticamente

        textFieldNEstaciones = new JTextField();
        textFieldNEstaciones.setBounds(314, 11, 86, 20);
        contentPane.add(textFieldNEstaciones);
        textFieldNEstaciones.setColumns(10);
        textFieldNEstaciones.setText("" + numEst);

        JLabel lblNewLabel = new JLabel("Introduce el número de estaciones a consultar:");
        lblNewLabel.setBounds(10, 14, 275, 14);
        contentPane.add(lblNewLabel);

        JLabel lblNewLabel_1 = new JLabel("Obtener Datos de Estaciones:");
        lblNewLabel_1.setBounds(179, 39, 221, 14);
        contentPane.add(lblNewLabel_1);

        JLabel lblNewLabel_2 = new JLabel("Estado Conexión:");
        lblNewLabel_2.setBounds(179, 202, 215, 14);
        contentPane.add(lblNewLabel_2);

        JLabel lblNewLabel_3 = new JLabel("Primero Obtener Datos de Estaciones y Conectar con BDD");
        lblNewLabel_3.setBounds(146, 254, 278, 14);
        contentPane.add(lblNewLabel_3);

        // MOSTRAR DATOS EN TEXTAREA
        JButton btnNewButtonDatos = new JButton("Datos");
        btnNewButtonDatos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    numEst = Integer.parseInt(textFieldNEstaciones.getText().trim());
                } catch (NumberFormatException ex) {
                    numEst = 3;
                    textFieldNEstaciones.setText("3");
                }
                textAreaDatos.setText("Consultando la API...\n");
                dJSon = new DatosJSon(numEst);
                dJSon.mostrarDatos(numEst);
                String datos = dJSon.getDatos();
                if (datos == null || datos.isEmpty()) {
                    textAreaDatos.setText("No se han podido obtener datos.\nRevisa la conexión a Internet.");
                } else {
                    textAreaDatos.setText(datos);
                }
            }
        });
        btnNewButtonDatos.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            }
        });
        btnNewButtonDatos.setBounds(10, 45, 111, 23);
        contentPane.add(btnNewButtonDatos);

        // AÑADIR A BDD
        JButton btnNewButtonAdd = new JButton("Añadir a BDD");
        btnNewButtonAdd.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            	// Validación de la Conexión a BDD
                if (con == null) {
                    lblNewLabel_3.setText("¡Conecta primero con la BDD!");
                    return;
                }
                // Obtengo los valores de los objetos
                String[] values = dJSon.getValues();
                // Validación de los valores, que no sean nulos o vacíos
                if (values == null || values.length == 0 || values[0].isEmpty()) {
                    lblNewLabel_3.setText("¡Obtén los datos de la API primero!");
                    return;
                }
                int insertados = 0;
                // Bucle que inserta los valores en la BDD
                for (String val : values) {
                    if (val != null && !val.isEmpty()) {
                        String sql = "INSERT INTO historico "
                                + "(estacion_id, direccion, bicis_disponibles, "
                                + "anclajes_libres, estado_operativo, ubicación) "
                                + "VALUES " + val;
                        try {
                            s.executeUpdate(sql);
                            insertados++;
                        } catch (SQLException ex) {
                            Logger.getLogger(ConexionBDD.class.getName())
                                  .log(Level.SEVERE, "Error INSERT: " + ex.getMessage(), ex);
                        }
                    }
                }
                lblNewLabel_3.setText(insertados + " estacion(es) insertadas correctamente ✔");
            }
        });
        btnNewButtonAdd.setBounds(10, 250, 111, 23);
        contentPane.add(btnNewButtonAdd);

        // CONECTAR CON BDD
        JButton btnNewButtonConectar = new JButton("Conectar");
        btnNewButtonConectar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Connection c = conector();
                if (c != null) {
                    lblNewLabel_2.setText("Conexión establecida ✔");
                } else {
                    lblNewLabel_2.setText("Error de conexión – revisa MySQL");
                }
            }
        });
        btnNewButtonConectar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            }
        });
        btnNewButtonConectar.setBounds(10, 188, 111, 23);
        contentPane.add(btnNewButtonConectar);

        // CERRAR CONEXION
        JButton btnNewButtonCerrarConex = new JButton("Cerrar Conexión");
        btnNewButtonCerrarConex.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (con != null) {
                    try {
                        con.close();
                        con = null;
                        lblNewLabel_2.setText("Conexión cerrada");
                    } catch (SQLException ex) {
                        Logger.getLogger(ConexionBDD.class.getName())
                              .log(Level.SEVERE, null, ex);
                    }
                }
            }
        });
        btnNewButtonCerrarConex.setBounds(191, 289, 124, 23);
        contentPane.add(btnNewButtonCerrarConex);

        //dJSon = new DatosJSon(numEst);
        textFieldNEstaciones.setText("" + numEst);
    }

    public Connection conector() {
        // Reseteamos a null la conexion a la bd
        con = null;
        try {
            Class.forName(driver);
            // Nos conectamos a la bd
            con = (Connection) DriverManager.getConnection(url, user, pass);
            s = con.createStatement();
            return con;
        }
        // Si la conexion NO fue exitosa mostramos un mensaje de error
        catch (ClassNotFoundException | SQLException e) {
            return null;
        }
    }
}