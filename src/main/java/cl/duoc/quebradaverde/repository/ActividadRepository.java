package cl.duoc.quebradaverde.repository;

import cl.duoc.quebradaverde.Configuracion;
import cl.duoc.quebradaverde.dao.ActividadDAO;
import cl.duoc.quebradaverde.dao.EstablecimientoDAO;
import cl.duoc.quebradaverde.excepciones.ValidacionException;
import cl.duoc.quebradaverde.modelo.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ActividadRepository {

    
    public static final String FORMATO_CODIGO = "^AMB-\\d{4}$";

    private final ActividadDAO actividadDAO;
    private final EstablecimientoDAO establecimientoDAO;

    // Recibe los DAO para consultar y guardar datos.
    public ActividadRepository(ActividadDAO actividadDAO, EstablecimientoDAO establecimientoDAO) {
        this.actividadDAO = actividadDAO;
        this.establecimientoDAO = establecimientoDAO;
    }

    
    // Obtiene las actividades y recalcula los descuentos si corresponde.
    public List<ActividadAmbiental> listarActividades() throws SQLException {
        List<ActividadAmbiental> lista = actividadDAO.listar();
        aplicarDescuentoR4(lista);
        return lista;
    }

    // Consulta los establecimientos disponibles.
    public List<Establecimiento> listarEstablecimientos() throws SQLException {
        return establecimientoDAO.listar();
    }

    
    // Valida el código, el estado inicial y los cupos antes de registrar.
    public void registrar(ActividadAmbiental a) throws ValidacionException, SQLException {
        validarCodigo(a.getCodigo());
        validarDatos(a);
        if (actividadDAO.existe(a.getCodigo())) {
            throw new ValidacionException("Ya existe una actividad con el codigo " + a.getCodigo()
                    + ". El codigo no se puede repetir.");
        }
        if (a.getEstado() != Estado.REGISTRADO) {
            throw new ValidacionException("Toda actividad nueva debe comenzar en estado Registrado.");
        }

        if (Configuracion.R2_LIMITE_POR_ESTABLECIMIENTO) {
            int cantidad = actividadDAO.contarPorEstablecimiento(a.getEstablecimiento().getCodigo());
            if (cantidad >= Configuracion.MAX_POR_ESTABLECIMIENTO) {
                throw new ValidacionException("El establecimiento " + a.getNombreEstablecimiento()
                        + " ya tiene " + cantidad + " actividades. El maximo permitido es "
                        + Configuracion.MAX_POR_ESTABLECIMIENTO + ".");
            }
        }

        if (Configuracion.R3_CAPACIDAD_POR_TIPO) {
            validarCapacidadTipo(a.getTipo());
        }
        actividadDAO.insertar(a);
    }

    
    // Valida el cambio de estado y los cupos antes de guardar.
    public void actualizar(ActividadAmbiental a, Estado estadoAnterior, String codigoEstablecimientoAnterior)
            throws ValidacionException, SQLException {
        validarDatos(a);

        if (Configuracion.R1_AVANCE_ESTADO) {
            if (estadoAnterior.esUltimo()) {
                throw new ValidacionException("La actividad esta Cerrada y no puede editarse.");
            }
            boolean mismo = a.getEstado() == estadoAnterior;
            boolean siguiente = a.getEstado() == estadoAnterior.siguiente();
            if (!mismo && !siguiente) {
                throw new ValidacionException("El estado solo puede avanzar de " + estadoAnterior
                        + " a " + estadoAnterior.siguiente() + ".");
            }
        }

        // Si cambia de establecimiento, se revisan los cupos del nuevo.
        if (Configuracion.R2_LIMITE_POR_ESTABLECIMIENTO
                && !a.getEstablecimiento().getCodigo().equals(codigoEstablecimientoAnterior)) {
            int cantidad = actividadDAO.contarPorEstablecimiento(a.getEstablecimiento().getCodigo());
            if (cantidad >= Configuracion.MAX_POR_ESTABLECIMIENTO) {
                throw new ValidacionException("El establecimiento " + a.getNombreEstablecimiento()
                        + " ya tiene el maximo de " + Configuracion.MAX_POR_ESTABLECIMIENTO + " actividades.");
            }
        }

        // Al reabrir una actividad, vuelve a ocupar un cupo.
        if (Configuracion.R3_CAPACIDAD_POR_TIPO && estadoAnterior.esUltimo() && !a.getEstado().esUltimo()) {
            validarCapacidadTipo(a.getTipo());
        }
        actividadDAO.actualizar(a);
    }

    
    // Verifica si se permite eliminar la actividad.
    public void eliminar(ActividadAmbiental a) throws ValidacionException, SQLException {
        if (Configuracion.R1_AVANCE_ESTADO && a.getEstado().esUltimo()) {
            throw new ValidacionException("La actividad esta Cerrada y no puede eliminarse.");
        }
        actividadDAO.eliminar(a.getCodigo());
    }

    
    // Revisa el código y el nombre antes de guardar el establecimiento.
    public Establecimiento registrarEstablecimiento(String codigo, String nombre)
            throws ValidacionException, SQLException {
        codigo = codigo == null ? "" : codigo.trim().toUpperCase();
        nombre = nombre == null ? "" : nombre.trim();
        if (codigo.isEmpty()) {
            throw new ValidacionException("Ingrese el codigo del establecimiento.");
        }
        if (codigo.length() > 20) {
            throw new ValidacionException("El codigo del establecimiento admite maximo 20 caracteres.");
        }
        if (nombre.isEmpty()) {
            throw new ValidacionException("Ingrese el nombre del establecimiento.");
        }
        if (nombre.length() > 100) {
            throw new ValidacionException("El nombre del establecimiento admite maximo 100 caracteres.");
        }
        if (establecimientoDAO.existe(codigo)) {
            throw new ValidacionException("Ya existe un establecimiento con el codigo " + codigo + ".");
        }
        Establecimiento e = new Establecimiento(codigo, nombre);
        establecimientoDAO.insertar(e);
        return e;
    }

    // Comprueba el formato del código de actividad.
    public static void validarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El codigo es obligatorio.");
        }
        if (!codigo.matches(FORMATO_CODIGO)) {
            throw new ValidacionException("El codigo debe tener el formato AMB-0000 (AMB, guion y 4 digitos). Ej: AMB-0001.");
        }
    }

    
    // Revisa los datos comunes y los campos propios de cada tipo.
    public static void validarDatos(ActividadAmbiental a) throws ValidacionException {
        if (a.getDescripcion() == null || a.getDescripcion().isBlank()) {
            throw new ValidacionException("La descripcion es obligatoria.");
        }
        if (a.getDescripcion().length() > 200) {
            throw new ValidacionException("La descripcion admite maximo 200 caracteres.");
        }
        validarRango("Participantes", a.getParticipantes(), 1, 40);
        validarRango("Duracion (horas)", a.getDuracionHoras(), 1, 6);
        if (a.getFechaRegistro() == null) {
            throw new ValidacionException("La fecha de registro es obligatoria.");
        }
        if (a.getEstado() == null) {
            throw new ValidacionException("Seleccione un estado.");
        }
        if (a.getEstablecimiento() == null) {
            throw new ValidacionException("Seleccione o registre un establecimiento.");
        }
        if (a instanceof VisitaGuiada v) {
            if (v.getDificultad() == null) {
                throw new ValidacionException("Seleccione la dificultad (Baja, Media o Alta).");
            }
            validarRango("Longitud del sendero (km)", v.getLongitudKm(), 1, 5);
        } else if (a instanceof Taller t) {
            if (t.getTema() == null) {
                throw new ValidacionException("Seleccione el tema (Semillas, Compostaje o Agua).");
            }
            if (t.getKit() == null) {
                throw new ValidacionException("Seleccione el kit de materiales (Basico o Completo).");
            }
        }
    }

    
    // Convierte el texto a entero y comprueba el rango.
    public static int leerEntero(String texto, String campo, int min, int max) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        int valor;
        try {
            valor = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un numero entero.");
        }
        validarRango(campo, valor, min, max);
        return valor;
    }

    
    // Acepta coma o punto como separador decimal.
    public static double leerDecimal(String texto, String campo, double min, double max) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        double valor;
        try {
            valor = Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un numero (ej: 2.5).");
        }
        validarRango(campo, valor, min, max);
        return valor;
    }

    // Comprueba que el número esté dentro de los límites.
    private static void validarRango(String campo, int valor, int min, int max) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo " + campo + " debe estar entre " + min + " y " + max + ".");
        }
    }

    // Revisa el rango y permite como máximo un decimal.
    private static void validarRango(String campo, double valor, double min, double max)
            throws ValidacionException {
        if (!Double.isFinite(valor) || valor < min || valor > max) {
            throw new ValidacionException("El campo " + campo + " debe estar entre "
                    + (int) min + " y " + (int) max + ".");
        }
        if (BigDecimal.valueOf(valor).stripTrailingZeros().scale() > 1) {
            throw new ValidacionException("El campo " + campo + " admite hasta un decimal.");
        }
    }

    // Verifica si quedan cupos para el tipo de actividad.
    private void validarCapacidadTipo(TipoActividad tipo) throws ValidacionException, SQLException {
        int activas = actividadDAO.contarActivasPorTipo(tipo);
        if (activas >= Configuracion.MAX_ACTIVAS_POR_TIPO) {
            throw new ValidacionException("Ya hay " + activas + " actividades activas de tipo " + tipo
                    + ". La capacidad maxima es " + Configuracion.MAX_ACTIVAS_POR_TIPO
                    + " (no se cuentan las Cerradas).");
        }
    }

    
    // Marca las actividades con descuento según la cantidad por establecimiento.
    private void aplicarDescuentoR4(List<ActividadAmbiental> lista) {
        Map<String, Integer> conteo = new HashMap<>();
        for (ActividadAmbiental a : lista) {
            conteo.merge(a.getEstablecimiento().getCodigo(), 1, Integer::sum);
        }
        for (ActividadAmbiental a : lista) {
            boolean aplica = Configuracion.R4_DESCUENTO_CANTIDAD
                    && conteo.get(a.getEstablecimiento().getCodigo()) >= Configuracion.MIN_PARA_DESCUENTO;
            a.setConDescuento(aplica);
        }
    }
}
