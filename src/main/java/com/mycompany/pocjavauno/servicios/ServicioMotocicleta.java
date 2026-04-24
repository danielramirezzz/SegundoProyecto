/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.servicios;

import com.mycompany.pocjavauno.data.DatabaseConnection;
import com.mycompany.pocjavauno.gui.GUIPrincipal;
import com.mycompany.pocjavauno.model.Concesionario;
import com.mycompany.pocjavauno.model.Motocicleta;
import java.io.RandomAccessFile;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 *
 * @author Unibague
 */
public class ServicioMotocicleta {

    private static Connection conn = null;
    private static Statement stmt = null;
    private static ResultSet rs = null;

    public static final String NOM_ARCHIVO_MOTOCICLETA = "data//motocicleta.txt";

    public static List<Motocicleta> listarMotocicletas() {
        String placa;
        String referencia;
        String color;
        int cilindraje;
        double precio;
        boolean impuesto;
        String estado;
        String nit;

        List<Motocicleta> motocicletas = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();
                String selectDataSQL = "SELECT * FROM MOTOCICLETA";
                rs = stmt.executeQuery(selectDataSQL);

                while (rs.next()) {
                    placa = rs.getString("PLACA");
                    referencia = rs.getString("REFERENCIA");
                    color = rs.getString("COLOR");
                    cilindraje = rs.getInt("CILINDRAJE");
                    precio = rs.getDouble("PRECIO");
                    impuesto = rs.getInt("IMPUESTO") == 1;
                    estado = rs.getString("ESTADO");
                    nit = rs.getString("NIT");

                    Motocicleta moto = new Motocicleta(placa, referencia, color, cilindraje, precio, impuesto, estado, nit);
                    motocicletas.add(moto);
                }

                conn.close();
            }
        } catch (Exception ex) {
            System.out.println("Error al listar motocicletas! " + ex.getMessage());
        }

        return motocicletas;
    }

    public static boolean grabarMotocicleta(Motocicleta moto) {
        try {
            conn = DatabaseConnection.getConnection();

            if (conn != null) {

                stmt = conn.createStatement();

                String insertDataSQL = "INSERT INTO MOTOCICLETA (PLACA, REFERENCIA, COLOR, CILINDRAJE, PRECIO, IMPUESTO, ESTADO, NIT) VALUES('"
                        + moto.getPlaca() + "', '"
                        + moto.getReferencia() + "', '"
                        + moto.getColor() + "', "
                        + moto.getCilindraje() + ", "
                        + moto.getPrecio() + ", "
                        + (moto.isImpuesto() ? 1 : 0) + ", '"
                        + moto.getEstado() + "', '"
                        + moto.getNit() + "')";
                int rowsAffected = stmt.executeUpdate(insertDataSQL);
                conn.close();
            } else {
                return false;
            }

        } catch (Exception ex) {
            System.out.println("Error! " + ex);
            return false;
        }
        return true;
    }

    public static Motocicleta buscarMoto(String placaBuscar) {
        String placa;
        String referencia;
        String color;
        int cilindraje;
        double precio;
        boolean impuesto;
        String estado;
        String nit;

        Motocicleta moto = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String selectDataSQL = "SELECT * FROM MOTOCICLETA WHERE PLACA = '" + placaBuscar.trim() + "'";
                rs = stmt.executeQuery(selectDataSQL);

                if (rs.next()) {
                    placa = rs.getString("PLACA");
                    referencia = rs.getString("REFERENCIA");
                    color = rs.getString("COLOR");
                    cilindraje = rs.getInt("CILINDRAJE");
                    precio = rs.getDouble("PRECIO");
                    impuesto = rs.getBoolean("IMPUESTO");
                    estado = rs.getString("ESTADO");
                    nit = rs.getString("NIT");

                    moto = new Motocicleta(placa, referencia, color, cilindraje, precio, impuesto, estado, nit);
                }
                conn.close();
            }
        } catch (Exception ex) {
            System.out.println("Error al buscar concesionario en la BD! " + ex.getMessage());
        }

        return moto;
    }

    public static boolean actualizarMoto(String placaAct, String referenciaAct, String colorAct, int cilindrajeAct, double precioAct, boolean impuestoAct, String nitAct) {
        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String updateSQL = "UPDATE MOTOCICLETA SET "
                        + "REFERENCIA = '" + referenciaAct + "', "
                        + "COLOR = '" + colorAct + "', "
                        + "CILINDRAJE = " + cilindrajeAct + ", "
                        + "PRECIO = " + precioAct + ", "
                        + "IMPUESTO = " + (impuestoAct ? 1 : 0) + ", "
                        + "NIT = '" + nitAct + "' "
                        + "WHERE PLACA = '" + placaAct.trim() + "'";

                int filasAfectadas = stmt.executeUpdate(updateSQL);

                stmt.close();
                conn.close();

                return filasAfectadas > 0;
            }
        } catch (Exception ex) {
            System.out.println("Error al actualizar la motocicleta: " + ex.getMessage());
        }
        return false;
    }

    public static boolean eliminarMoto(String eliminarPlaca) {
        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String updateSQL = "UPDATE MOTOCICLETA SET "
                        + "ESTADO = ' IN ' "
                        + "WHERE PLACA = '" + eliminarPlaca.trim() + "'";

                int filasAfectadas = stmt.executeUpdate(updateSQL);

                stmt.close();
                conn.close();

                if (filasAfectadas > 0) {
                    return true;
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al eliminar la motocicleta: " + ex.getMessage());
        }
        return false;
    }

    public static double sumatoriaPrecios() {
        double sumatoria = 0;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String selectDataSQL = "SELECT PRECIO FROM MOTOCICLETA";
                rs = stmt.executeQuery(selectDataSQL);

                while (rs.next()) {
                    sumatoria = sumatoria + rs.getDouble("PRECIO");
                }
                conn.close();
            }
        } catch (Exception ex) {
            System.out.println("Error al buscar concesionario en la BD! " + ex.getMessage());
        }
        return sumatoria;
    }

    public static String formatString(String cad, int tam) {
        if (cad.length() < tam) {
            cad = cad + " ".repeat(tam - cad.length());
        } else {
            cad = cad.substring(0, tam);
        }

        return cad;
    }

    public static int contarMotosPorNit(String nitMoto) {
        int contador = 0;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();
                String countSQL = "SELECT COUNT(*) AS TOTAL FROM MOTOCICLETA WHERE NIT = '" + nitMoto.trim() + "'";
                rs = stmt.executeQuery(countSQL);

                if (rs.next()) {
                    contador = rs.getInt("TOTAL");
                }
                conn.close();
            }
        } catch (Exception ex) {
            System.out.println("Error al contar motocicletas en la BD: " + ex.getMessage());
        }
        return contador;
    }

    public static boolean actualizarNit(String nitAct, String placaAct) {
        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String updateSQL = "UPDATE MOTOCICLETA SET "
                        + "NIT = '" + nitAct + "' "
                        + "WHERE PLACA = '" + placaAct.trim() + "'";

                int filasAfectadas = stmt.executeUpdate(updateSQL);

                stmt.close();
                conn.close();

                return filasAfectadas > 0;
            }
        } catch (Exception ex) {
            System.out.println("Error al actualizar la motocicleta: " + ex.getMessage());
        }
        return false;
    }
}
