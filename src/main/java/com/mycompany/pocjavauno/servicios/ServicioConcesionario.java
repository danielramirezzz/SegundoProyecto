/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.servicios;

import com.mycompany.pocjavauno.data.DatabaseConnection;
import com.mycompany.pocjavauno.gui.GUIPrincipal;
import com.mycompany.pocjavauno.model.Motocicleta;
import com.mycompany.pocjavauno.model.Concesionario;
import com.mycompany.pocjavauno.servicios.ServicioMotocicleta;
import static com.mycompany.pocjavauno.servicios.ServicioMotocicleta.NOM_ARCHIVO_MOTOCICLETA;
import static com.mycompany.pocjavauno.servicios.ServicioMotocicleta.formatString;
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
 * @author danip
 */
public class ServicioConcesionario {

    private static Connection conn = null;
    private static Statement stmt = null;
    private static ResultSet rs = null;

    public static final String NOM_ARCHIVO_CONCESIONARIO = "data//concesionario.txt";

    public static List<Concesionario> listarConcesionarios() {
        String nit;
        String razonSocial;
        boolean propio;
        int empleados;
        String estado;
        Concesionario conce = null;
        List<Concesionario> concesionarios = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();
                String selectDataSQL = "SELECT * FROM CONCESIONARIO";
                rs = stmt.executeQuery(selectDataSQL);

                while (rs.next()) {
                    nit = rs.getString("NIT");
                    razonSocial = rs.getString("RAZON_SOCIAL");
                    propio = rs.getBoolean("PROPIO");
                    empleados = rs.getInt("EMPLEADOS");
                    estado = rs.getString("ESTADO");

                    conce = new Concesionario(nit, razonSocial, propio, empleados, estado);
                    concesionarios.add(conce);
                }
                conn.close();
            }
        } catch (Exception ex) {
            System.out.println("Error! " + ex);
        }

        return concesionarios;
    }

    public static boolean grabarConcesionario(Concesionario conce) {
        try {

            conn = DatabaseConnection.getConnection();

            if (conn != null) {
                stmt = conn.createStatement();

                String insertDataSQL = "INSERT INTO CONCESIONARIO (NIT, RAZON_SOCIAL, PROPIO, EMPLEADOS, ESTADO) VALUES('"
                        + conce.getNit() + "', '"
                        + conce.getRazonSocial() + "', "
                        + (conce.isPropio() ? 1 : 0) + ", "
                        + conce.getEmpleados() + ", '"
                        + conce.getEstado() + "')";

                int rowsAffected = stmt.executeUpdate(insertDataSQL);
                conn.close();

                return rowsAffected > 0;
            } else {
                return false;
            }

        } catch (Exception ex) {
            System.out.println("Error al grabar concesionario! " + ex);
            return false;
        }
    }

    public static Concesionario buscarConcesionario(String buscarNit) {
        String nit;
        String razonSocial;
        boolean propio;
        int empleados;
        String estado;

        Concesionario concesionario = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String selectDataSQL = "SELECT * FROM CONCESIONARIO WHERE NIT = '" + buscarNit.trim() + "'";
                rs = stmt.executeQuery(selectDataSQL);

                if (rs.next()) {
                    nit = rs.getString("NIT");
                    razonSocial = rs.getString("RAZON_SOCIAL");
                    propio = rs.getBoolean("PROPIO");
                    empleados = rs.getInt("EMPLEADOS");
                    estado = rs.getString("ESTADO");

                    concesionario = new Concesionario(nit, razonSocial, propio, empleados, estado);
                }
                conn.close();
            }
        } catch (Exception ex) {
            System.out.println("Error al buscar concesionario en la BD! " + ex.getMessage());
        }

        return concesionario;
    }

    public static boolean actualizarConcesionario(String nitAct, String razonSocialAct, boolean propioAct, int empleadosAct) {
        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String updateSQL = "UPDATE CONCESIONARIO SET "
                        + "RAZON_SOCIAL = '" + razonSocialAct + "', "
                        + "PROPIO = '" + (propioAct ? 1 : 0) + "', "
                        + "EMPLEADOS = " + empleadosAct + " "
                        + "WHERE NIT = '" + nitAct.trim() + "'";

                int filasAfectadas = stmt.executeUpdate(updateSQL);

                stmt.close();
                conn.close();

                if (filasAfectadas > 0) {
                    return true;
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al actualizar el concesionario: " + ex.getMessage());
        }
        return false;
    }

    public static boolean eliminarConcesionario(String eliminarNit) {
        try {
            conn = DatabaseConnection.getConnection();
            if (conn != null) {
                stmt = conn.createStatement();

                String updateSQL = "UPDATE CONCESIONARIO SET "
                        + "ESTADO = ' IN ' "
                        + "WHERE NIT = '" + eliminarNit.trim() + "'";

                int filasAfectadas = stmt.executeUpdate(updateSQL);

                stmt.close();
                conn.close();

                if (filasAfectadas > 0) {
                    return true;
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al eliminar el concesionario: " + ex.getMessage());
        }
        return false;
    }

    public static String formatString(String cad, int tam) {
        if (cad.length() < tam) {
            cad = cad + " ".repeat(tam - cad.length());
        } else {
            cad = cad.substring(0, tam);
        }

        return cad;
    }

}
