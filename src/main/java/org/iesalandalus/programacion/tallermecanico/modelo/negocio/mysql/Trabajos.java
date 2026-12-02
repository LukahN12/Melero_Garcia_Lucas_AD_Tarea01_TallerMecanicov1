package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.*;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.ITrabajos;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Trabajos implements ITrabajos {
    private static Trabajos instancia;
    private Connection conexion;

    private Trabajos() {
    }

    public static Trabajos getInstancia() {
        if (instancia == null) {
            instancia = new Trabajos();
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
    public List<Trabajo> get() {
        if (conexion == null){
            System.out.println("ES NULA!");
        }

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajos";
        Trabajo trabajo = null;
        try {
            assert conexion != null;
            Statement sentencia = conexion.createStatement();
            ResultSet resultado = sentencia.executeQuery(sql);
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                Cliente cliente = Clientes.getInstancia().buscar(Cliente.get(resultado.getString("cliente")));
                Vehiculo vehiculo = Vehiculos.getInstancia().buscar(Vehiculo.get(resultado.getString("vehiculo")));
                if (tipo.equals("Revisión")){
                     trabajo = new Revision(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                } else if (tipo.equals("Mecánico")) {
                    trabajo = new Mecanico(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                }
                if (resultado.getInt("horas") > 0){
                    assert trabajo != null;
                    trabajo.anadirHoras(resultado.getInt("horas"));
                }
                if (resultado.getDate("fechaFin") != null){
                    assert trabajo != null;
                    trabajo.cerrar(resultado.getDate("fechaFin").toLocalDate());
                }
                if (trabajo instanceof Mecanico mecanico){
                    if (resultado.getFloat("precioMaterial") > 0) {
                        mecanico.anadirPrecioMaterial(resultado.getFloat("precioMaterial"));
                    }
                }

                listaTrabajo.add(trabajo);
            }
            resultado.close();
            sentencia.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } catch (TallerMecanicoExcepcion e) {
            throw new RuntimeException(e);
        }

        return listaTrabajo;
    }

    @Override
    public List<Trabajo> get(Cliente cliente) {
        if (conexion == null){
            System.out.println("ES NULA!");
        }

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajo WHERE dni = ?";
        Trabajo trabajo = null;
        try {
            assert conexion != null;
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setString(1, cliente.getDni());
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                Cliente cliente1 = Clientes.getInstancia().buscar(Cliente.get(resultado.getString("cliente")));
                Vehiculo vehiculo = Vehiculos.getInstancia().buscar(Vehiculo.get(resultado.getString("vehiculo")));
                if (tipo.equals("Revisión")){
                    trabajo = new Revision(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                } else if (tipo.equals("Mecánico")) {
                    trabajo = new Mecanico(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                }
                if (resultado.getInt("horas") > 0){
                    assert trabajo != null;
                    trabajo.anadirHoras(resultado.getInt("horas"));
                }
                if (resultado.getDate("fechaFin") != null){
                    assert trabajo != null;
                    trabajo.cerrar(resultado.getDate("fechaFin").toLocalDate());
                }
                if (trabajo instanceof Mecanico mecanico){
                    if (resultado.getFloat("precioMaterial") > 0) {
                        mecanico.anadirPrecioMaterial(resultado.getFloat("precioMaterial"));
                    }
                }
                listaTrabajo.add(trabajo);
            }
            resultado.close();
            sentencia.close();
        }
        catch (SQLException e) {
            System.out.println(e.getMessage());
        } catch (TallerMecanicoExcepcion e) {
            throw new RuntimeException(e);
        }

        return listaTrabajo;
    }

    @Override
    public List<Trabajo> get(Vehiculo vehiculo) {
        if (conexion == null){
            System.out.println("ES NULA!");
        }

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajo WHERE matricula = ?";
        Trabajo trabajo = null;
        try {
            assert conexion != null;
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setString(1, vehiculo.matricula());
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                Cliente cliente = Clientes.getInstancia().buscar(Cliente.get(resultado.getString("cliente")));
                Vehiculo vehiculo1 = Vehiculos.getInstancia().buscar(Vehiculo.get(resultado.getString("vehiculo")));
                if (tipo.equals("Revisión")){
                    trabajo = new Revision(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                } else if (tipo.equals("Mecánico")) {
                    trabajo = new Mecanico(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                }
                if (resultado.getInt("horas") > 0){
                    assert trabajo != null;
                    trabajo.anadirHoras(resultado.getInt("horas"));
                }
                if (resultado.getDate("fechaFin") != null){
                    assert trabajo != null;
                    trabajo.cerrar(resultado.getDate("fechaFin").toLocalDate());
                }
                if (trabajo instanceof Mecanico mecanico){
                    if (resultado.getFloat("precioMaterial") > 0) {
                        mecanico.anadirPrecioMaterial(resultado.getFloat("precioMaterial"));
                    }
                }
                listaTrabajo.add(trabajo);
            }
            resultado.close();
            sentencia.close();
        }
        catch (SQLException e) {
            System.out.println(e.getMessage());
        } catch (TallerMecanicoExcepcion e) {
            throw new RuntimeException(e);
        }

        return listaTrabajo;
    }

    @Override
    public Map<TipoTrabajo, Integer> getEstadisticasMensuales(LocalDate mes) {
        return Map.of();
    }

    @Override
    public void insertar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        if (buscar(trabajo) != null) {
            System.out.println("El trabajo a insertar existe para el cliente: " + trabajo.getCliente() + " con la fecha de inicio " + trabajo.getFechaInicio());
        } else {
            String sql = "INSERT INTO trabajos (cliente,vehiculo,fechaInicio,fechaFin,tipo,horas,precioMaterial) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try {
                System.out.println("Sentencia: " + sql);
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setObject(1, trabajo.getCliente().getDni());
                sentencia.setObject(2, trabajo.getVehiculo().matricula());
                sentencia.setDate(3, Date.valueOf(trabajo.getFechaInicio()));
                if (trabajo.getFechaFin() != null){
                    sentencia.setDate(4,Date.valueOf(trabajo.getFechaFin()));
                } else {
                    sentencia.setDate(4,null);
                }
                if (trabajo instanceof Revision revision){
                    sentencia.setString(5, "Revisión");
                    sentencia.setFloat(7,0);
                } else if (trabajo instanceof Mecanico mecanico){
                    sentencia.setString(5, "Mecánico");
                    sentencia.setFloat(7,mecanico.getPrecioMaterial());
                }
                sentencia.setInt(6,trabajo.getHoras());
                int filas = sentencia.executeUpdate();
                System.out.println("Insertado:" + filas);
                sentencia.close();
            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }
        }
    }

    @Override
    public Trabajo anadirHoras(Trabajo trabajo, int horas) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo, "No puedo añadir horas a un trabajo nulo.");
        String sql = "UPDATE trabajos SET horas = ? WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
        System.out.println(horas + trabajo.getHoras());
        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setInt(1,( horas + trabajo.getHoras() ));
            sentencia.setString(2,trabajo.getCliente().getDni());
            sentencia.setString(3,trabajo.getVehiculo().matricula());
            sentencia.setDate(4,Date.valueOf(trabajo.getFechaInicio()));
            int filas = sentencia.executeUpdate();
            System.out.println("Actualizados:" + filas);
            sentencia.close();
        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }

        Trabajo resultado = Trabajos.getInstancia().buscar(trabajo);
        System.out.println(resultado);

        return resultado;
    }

    @Override
    public Trabajo anadirPrecioMaterial(Trabajo trabajo, float precioMaterial) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo, "No puedo añadir horas a un trabajo nulo.");
        String sql = "UPDATE trabajos SET precioMaterial = ? WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
        if (trabajo instanceof Mecanico mecanico){
            System.out.println(precioMaterial + mecanico.getPrecioMaterial());
            try {
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setFloat(1,( precioMaterial + mecanico.getPrecioMaterial()));
                sentencia.setString(2,trabajo.getCliente().getDni());
                sentencia.setString(3,trabajo.getVehiculo().matricula());
                sentencia.setDate(4,Date.valueOf(trabajo.getFechaInicio()));
                int filas = sentencia.executeUpdate();
                System.out.println("Actualizados:" + filas);
                sentencia.close();
            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }
        }
        Trabajo resultado = Trabajos.getInstancia().buscar(trabajo);
        System.out.println(resultado);
        return resultado;
    }

    @Override
    public Trabajo cerrar(Trabajo trabajo, LocalDate fechaFin) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo, "No puedo añadir horas a un trabajo nulo.");
        String sql = "UPDATE trabajos SET fechaFin = ? WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setDate(1,Date.valueOf(fechaFin));
            sentencia.setString(2,trabajo.getCliente().getDni());
            sentencia.setString(3,trabajo.getVehiculo().matricula());
            sentencia.setDate(4,Date.valueOf(trabajo.getFechaInicio()));
            int filas = sentencia.executeUpdate();
            System.out.println("Actualizados:" + filas);
            sentencia.close();
        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }

        Trabajo resultado = Trabajos.getInstancia().buscar(trabajo);
        System.out.println(resultado);

        return resultado;
    }

    @Override
    public Trabajo buscar(Trabajo trabajo) {
        Objects.requireNonNull(trabajo);
        Trabajo buscado = null;

        String sql = "SELECT * FROM trabajos WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
            try {
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setString(1,trabajo.getCliente().getDni());
                sentencia.setString(2,trabajo.getVehiculo().matricula());
                sentencia.setDate(3,Date.valueOf(trabajo.getFechaInicio()));
                ResultSet resultado = sentencia.executeQuery();
                while (resultado.next()) {
                    String tipo = resultado.getString("tipo");
                    Cliente cliente = Clientes.getInstancia().buscar(Cliente.get(resultado.getString("cliente")));
                    Vehiculo vehiculo = Vehiculos.getInstancia().buscar(Vehiculo.get(resultado.getString("vehiculo")));
                    if (tipo.equals("Revisión")){
                        trabajo = new Revision(
                                cliente,
                                vehiculo,
                                resultado.getDate("fechaInicio").toLocalDate());
                    } else if (tipo.equals("Mecánico")) {
                        trabajo = new Mecanico(
                                cliente,
                                vehiculo,
                                resultado.getDate("fechaInicio").toLocalDate());
                    }
                    if (resultado.getInt("horas") > 0){
                        assert trabajo != null;
                        trabajo.anadirHoras(resultado.getInt("horas"));
                    }
                    if (resultado.getDate("fechaFin") != null){
                        assert trabajo != null;
                        trabajo.cerrar(resultado.getDate("fechaFin").toLocalDate());
                    }
                    if (trabajo instanceof Mecanico mecanico){
                        if (resultado.getFloat("precioMaterial") > 0) {
                            mecanico.anadirPrecioMaterial(resultado.getFloat("precioMaterial"));
                        }
                    }
                    buscado = trabajo;
                }
                resultado.close();
                sentencia.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            } catch (TallerMecanicoExcepcion e) {
                throw new RuntimeException(e);
            }

        return buscado;
    }

    @Override
    public void borrar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        if (buscar(trabajo) == null) {
            System.out.println("El trabajo a borrar no existe, revisa los trabajo del cliente: " + trabajo.getCliente().getDni());
        } else {
            String sql = "DELETE from trabajos WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
            try {
                System.out.println("Sentencia: " + sql);
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setObject(1,trabajo.getCliente().getDni());
                sentencia.setObject(2,trabajo.getVehiculo().matricula());
                sentencia.setObject(3,Date.valueOf(trabajo.getFechaInicio()));
                int filas = sentencia.executeUpdate();
                sentencia.close();
                System.out.println("Borrado:" + filas);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
