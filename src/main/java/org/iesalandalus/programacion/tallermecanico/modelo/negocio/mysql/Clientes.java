package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.Cliente;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IClientes;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Clientes implements IClientes {
    private static Clientes instancia;
    private Connection conexion;

    private Clientes() {
    }

    public static Clientes getInstancia() {
        if (instancia == null) {
            instancia = new Clientes();
        }
        return instancia;
    }

    @Override
    public void comenzar() {
        conexion = MySQL.getConnection();
    }

    @Override
    public void terminar() {
        MySQL.cerrarConexion();
    }

    @Override
    public List<Cliente> get() {
        Objects.requireNonNull(conexion,"Para poder conseguir los clientes la conexion no debe ser nula");

        List<Cliente> listaClientes = new ArrayList<>();
        String sql = "SELECT * FROM clientes";

        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                Cliente cliente = new Cliente(resultado.getString("nombre"),
                        resultado.getString("dni"),
                        resultado.getString("telefono"));
                listaClientes.add(cliente);
            }
            resultado.close();
            sentencia.close();
        }
        catch (SQLException e) {
            System.out.println("ERROR MySQL: " + e.getMessage());
        }

        return listaClientes;
    }

    @Override
    public void insertar(Cliente cliente) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente,"El cliente a insertar NO puede ser nulo");
        int cantidad = 0;
        if (buscar(cliente) != null) {
            System.out.println("El cliente a insertar existe: " + cliente.getDni());
        } else {
            String sql = "INSERT INTO clientes (nombre, dni, telefono) VALUES (?, ?, ?)";
            try {
                System.out.println("Sentencia: " + sql);
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setString(1, cliente.getNombre());
                sentencia.setString(2, cliente.getDni());
                sentencia.setString(3, cliente.getTelefono());
                int filas = sentencia.executeUpdate();
                System.out.println("Insertado:" + filas);
                sentencia.close();
            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }
        }
    }

    @Override
    public Cliente modificar(Cliente cliente, String nombre, String telefono) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente,"El cliente a modificar no debe ser nulo");
        Cliente ClienteBuscado = buscar(cliente);
        if (ClienteBuscado == null) {
            throw new TallerMecanicoExcepcion("No existe ningún cliente con ese DNI.");
        }

        String nombreFinal;
        String telefonoFinal;

        if (nombre == null || nombre.isBlank()){
            nombreFinal = ClienteBuscado.getNombre();
        } else {
            nombreFinal = nombre;
        }

        if (telefono == null || telefono.isBlank()){
            telefonoFinal = ClienteBuscado.getTelefono();
        } else {
            telefonoFinal = telefono;
        }

        String consultaSQL = "UPDATE clientes SET nombre = ?, telefono = ? WHERE dni = ?";
        try {
            PreparedStatement sentencia = conexion.prepareStatement(consultaSQL);
            sentencia.setString(1, nombreFinal);
            sentencia.setString(2, telefonoFinal);
            sentencia.setString(3, ClienteBuscado.getDni());
            sentencia.executeUpdate();
            sentencia.close();
        } catch (SQLException e) {
            System.out.println("ERROR MySQL: " + e.getMessage());
        }
        return buscar(ClienteBuscado);
    }

    @Override
    public Cliente buscar(Cliente cliente) {
        Objects.requireNonNull(cliente,"El cliente a buscar no puede ser nulo");
        Cliente buscado = null;
        String sql = "SELECT * FROM clientes WHERE dni = ?" ;
        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setString(1,cliente.getDni());
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                buscado = new Cliente(resultado.getString("nombre"),
                        resultado.getString("dni"),
                        resultado.getString("telefono"));
            }
            resultado.close();
            sentencia.close();
        } catch (SQLException e) {
            System.out.println("ERROR MySQL: " + e.getMessage());
        }
        return buscado;
    }

    @Override
    public void borrar(Cliente cliente) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente,"El cliente a borrar no puede ser nulo");
        String sql = "DELETE from clientes WHERE dni = ?";
        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setString(1,cliente.getDni());
            int filas = sentencia.executeUpdate();
            sentencia.close();
            System.out.println("Borrado:" + filas);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

}
