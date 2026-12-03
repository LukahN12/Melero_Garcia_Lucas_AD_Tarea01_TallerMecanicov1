package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.*;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.ITrabajos;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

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
        Objects.requireNonNull(conexion,"Existe un error con la conexión que provoca que sea nula al realizar el get");

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajos";
        Trabajo trabajo = null;
        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                Cliente cliente = Clientes.getInstancia().buscar(Cliente.get(resultado.getString("cliente")));
                Vehiculo vehiculo = Vehiculos.getInstancia().buscar(Vehiculo.get(resultado.getString("vehiculo")));
                if (tipo.equals("Revisión")) {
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

                try {
                    if (resultado.getInt("horas") > 0) {
                        assert trabajo != null;
                        trabajo.anadirHoras(resultado.getInt("horas"));
                    }
                    if (resultado.getDate("fechaFin") != null) {
                        assert trabajo != null;
                        trabajo.cerrar(resultado.getDate("fechaFin").toLocalDate());
                    }
                    if (trabajo instanceof Mecanico mecanico) {
                        if (resultado.getFloat("precioMaterial") > 0) {
                            mecanico.anadirPrecioMaterial(resultado.getFloat("precioMaterial"));
                        }
                    }
                } catch (TallerMecanicoExcepcion e) {
                    System.out.println("ERROR: " + e.getMessage());
                }

                listaTrabajo.add(trabajo);
            }
            resultado.close();
            sentencia.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
            return listaTrabajo;
    }

    @Override
    public List<Trabajo> get(Cliente cliente) {
        Objects.requireNonNull(cliente,"El cliente no puede ser nulo.");
        List<Trabajo> trabajosCliente;
        List<Trabajo> trabajos = get();
        trabajosCliente = trabajos.stream()
                .filter(trabajo -> trabajo.getCliente().equals(cliente))
                .collect(Collectors.toList());
        return trabajosCliente;
    }

    @Override
    public List<Trabajo> get(Vehiculo vehiculo) {
        Objects.requireNonNull(vehiculo,"El vehiculo no puede ser nulo.");
        List<Trabajo> trabajosVehiculos = new ArrayList<>();
        List<Trabajo> trabajos = get();
        for (Trabajo trabajo : trabajos) {
            if (trabajo.getVehiculo().equals(vehiculo)) {
                trabajosVehiculos.add(trabajo);
            }
        }
        return trabajosVehiculos;
    }

    @Override
    public Map<TipoTrabajo, Integer> getEstadisticasMensuales(LocalDate mes) {
        Objects.requireNonNull(mes, "El mes no puede ser nulo.");
        Map<TipoTrabajo, Integer> estadisticas = inicializarEstadisticas();
        String consultaSQL = "SELECT tipo, COUNT(*) AS total FROM trabajos WHERE MONTH(fechaInicio) = ? AND YEAR(fechaInicio) = ? GROUP BY tipo";
        try {
            PreparedStatement sentencia = conexion.prepareStatement(consultaSQL);
            sentencia.setInt(1, mes.getMonthValue());
            sentencia.setInt(2, mes.getYear());
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                int total = resultado.getInt("total");

                if (tipo.equalsIgnoreCase(TipoTrabajo.REVISION.toString())) {
                    estadisticas.put(TipoTrabajo.REVISION, total);
                } else {
                    estadisticas.put(TipoTrabajo.MECANICO, total);
                }
            }
            sentencia.close();
            resultado.close();
        } catch (SQLException e) {
            System.out.println("ERROR MySQL: " + e.getMessage());
        }
        return estadisticas;
    }

    private Map<TipoTrabajo, Integer> inicializarEstadisticas() {
        Map<TipoTrabajo, Integer> estadisticas = new EnumMap<>(TipoTrabajo.class);
        estadisticas.put(TipoTrabajo.REVISION, 0);
        estadisticas.put(TipoTrabajo.MECANICO, 0);
        return estadisticas;
    }


    @Override
    public void insertar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo,"El trabajo a buscar no debe ser nulo para poder insertarlo");
        comprobarTrabajo(trabajo.getCliente(), trabajo.getVehiculo(), trabajo.getFechaInicio());
        int filas = 0;
        String consultaSQL = "INSERT INTO trabajos (cliente, vehiculo, fechaInicio, fechaFin, horas, tipo, precioMaterial) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement sentencia = conexion.prepareStatement(consultaSQL);
            sentencia.setString(1, trabajo.getCliente().getDni());
            sentencia.setString(2, trabajo.getVehiculo().matricula());
            sentencia.setDate(3, Date.valueOf(trabajo.getFechaInicio()));
            sentencia.setDate(4, trabajo.estaCerrado() ? Date.valueOf(trabajo.getFechaFin()) : null);
            sentencia.setInt(5, trabajo.getHoras());
            sentencia.setString(6, TipoTrabajo.get(trabajo).toString());

            if (trabajo instanceof Mecanico mecanico) {
                sentencia.setFloat(7, mecanico.getPrecioMaterial());
            } else {
                sentencia.setNull(7, Types.FLOAT);
            }

            filas = sentencia.executeUpdate();
            sentencia.close();
        } catch (SQLException e) {
            System.out.println("ERROR MySQL: " + e.getMessage());
        }

        System.out.println("Filas insertadas: " + filas);
    }

    private void comprobarTrabajo(Cliente cliente, Vehiculo vehiculo, LocalDate fechaInicio) throws TallerMecanicoExcepcion {
        Trabajo trabajoTemporal = new Mecanico(cliente, vehiculo, fechaInicio);
        if (buscar(trabajoTemporal) != null) {
            throw new TallerMecanicoExcepcion("El trabajo ya existe.");
        }
    }

    @Override
    public Trabajo anadirHoras(Trabajo trabajo, int horas) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo, "No puedo añadir horas a un trabajo nulo.");
        Trabajo trabajoBuscado = buscar(trabajo);
        if (trabajoBuscado == null) {
            throw new TallerMecanicoExcepcion("El trabajo no existe.");
        } else {
            trabajoBuscado.anadirHoras(horas);
            String sql = "UPDATE trabajos SET horas = ? WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
            System.out.println(horas + trabajo.getHoras());
            try {
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setInt(1, trabajoBuscado.getHoras());
                sentencia.setString(2, trabajo.getCliente().getDni());
                sentencia.setString(3, trabajo.getVehiculo().matricula());
                sentencia.setDate(4, Date.valueOf(trabajo.getFechaInicio()));
                int filas = sentencia.executeUpdate();
                System.out.println("Actualizados:" + filas);
                sentencia.close();
            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }
        }
        return buscar(trabajoBuscado);
    }

    @Override
    public Trabajo anadirPrecioMaterial(Trabajo trabajo, float precioMaterial) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo, "No puedo añadir horas a un trabajo nulo.");
        Trabajo trabajoBuscado = buscar(trabajo);
        if (trabajoBuscado == null) {
            throw new TallerMecanicoExcepcion("El trabajo no existe.");
        } else {
            if (trabajoBuscado instanceof Mecanico mecanico) {
                mecanico.anadirPrecioMaterial(precioMaterial);
                String sql = "UPDATE trabajos SET precioMaterial = ? WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
                try {
                    PreparedStatement sentencia = conexion.prepareStatement(sql);
                    sentencia.setFloat(1, mecanico.getPrecioMaterial());
                    sentencia.setString(2, trabajoBuscado.getCliente().getDni());
                    sentencia.setString(3, trabajoBuscado.getVehiculo().matricula());
                    sentencia.setDate(4, Date.valueOf(trabajoBuscado.getFechaInicio()));
                    int filas = sentencia.executeUpdate();
                    System.out.println("Actualizados:" + filas);
                    sentencia.close();
                } catch (SQLException e) {

                    System.out.println(e.getMessage());
                }
            }
        }
        return buscar(trabajoBuscado);
    }

    @Override
    public Trabajo cerrar(Trabajo trabajo, LocalDate fechaFin) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo, "No puedo añadir horas a un trabajo nulo.");
        Trabajo trabajoBuscado = buscar(trabajo);
        if (trabajoBuscado == null) {
            throw new TallerMecanicoExcepcion("El trabajo no existe.");
        } else {
            trabajoBuscado.cerrar(fechaFin);
            String sql = "UPDATE trabajos SET fechaFin = ? WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
            try {
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setDate(1, Date.valueOf(trabajoBuscado.getFechaFin()));
                sentencia.setString(2, trabajo.getCliente().getDni());
                sentencia.setString(3, trabajo.getVehiculo().matricula());
                sentencia.setDate(4, Date.valueOf(trabajo.getFechaInicio()));
                int filas = sentencia.executeUpdate();
                System.out.println("Actualizados:" + filas);
                sentencia.close();
            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }

            Trabajo resultado = Trabajos.getInstancia().buscar(trabajo);
            System.out.println(resultado);
        }
        return buscar(trabajo);
    }

    @Override
    public Trabajo buscar(Trabajo trabajo) {
        Objects.requireNonNull(trabajo, "No se puede buscar un trabajo nulo.");
        Trabajo encontrado = null;
        String consultaSQL = "SELECT * FROM trabajos WHERE cliente = ? AND vehiculo = ? AND fechaInicio = ?";
        try {
            PreparedStatement sentencia = conexion.prepareStatement(consultaSQL);
            sentencia.setString(1, trabajo.getCliente().getDni());
            sentencia.setString(2, trabajo.getVehiculo().matricula());
            sentencia.setDate(3, Date.valueOf(trabajo.getFechaInicio()));
            ResultSet resultado = sentencia.executeQuery();
            if (resultado.next()) {
                String dni = resultado.getString("cliente");
                String matricula = resultado.getString("vehiculo");
                LocalDate fechaInicio = resultado.getDate("fechaInicio").toLocalDate();
                String tipo = resultado.getString("tipo");
                int horas = resultado.getInt("horas");
                float precioMaterial = resultado.getFloat("precioMaterial");
                Date fechaFin = resultado.getDate("fechaFin");

                Cliente cliente = Clientes.getInstancia().buscar(Cliente.get(dni));
                Vehiculo vehiculo = Vehiculos.getInstancia().buscar(Vehiculo.get(matricula));

                if (tipo.equalsIgnoreCase(TipoTrabajo.REVISION.toString())) {
                    encontrado = new Revision(cliente, vehiculo, fechaInicio);
                } else {
                    encontrado = new Mecanico(cliente, vehiculo, fechaInicio);
                }

                try {
                    if (horas > 0) {
                        encontrado.anadirHoras(horas);
                    }
                    if (encontrado instanceof Mecanico mecanico && precioMaterial > 0) {
                        mecanico.anadirPrecioMaterial(precioMaterial);
                    }
                    if (fechaFin != null) {
                        encontrado.cerrar(fechaFin.toLocalDate());
                    }
                } catch (TallerMecanicoExcepcion e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            sentencia.close();
            resultado.close();
        } catch (SQLException e) {
            System.out.println("ERROR MySQL: " + e.getMessage());
        }
        return encontrado;
    }

    @Override
    public void borrar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(trabajo,"No es posible buscar un trabajo nulo");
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
