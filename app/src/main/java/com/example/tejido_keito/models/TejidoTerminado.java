package com.example.tejido_keito.models;

/**
 * Un tejido que el usuario ya termino. Es lo que se guarda en Firebase Realtime Database
 * dentro de usuarios/{uid}/terminados.
 * <p>
 *     Firebase necesita el constructor vacio y los getters y setters publicos para
 *     convertir el nodo en objeto
 * </p>
 */
public class TejidoTerminado {

    private String id;
    private int patronId;
    private String nombrePatron;
    private int totalVueltas;
    private String fecha;

    /**
     * Constructor vacio, lo usa Firebase al leer los datos
     */
    public TejidoTerminado() {
    }

    /**
     * Crea un tejido terminado
     *
     * @param id            clave que genera push() en Firebase
     * @param patronId      id del patron en SQLite
     * @param nombrePatron  nombre del patron
     * @param totalVueltas  vueltas que tenia el patron
     * @param fecha         dia en que se termino (dd-MM-yyyy)
     */
    public TejidoTerminado(String id, int patronId, String nombrePatron,
                           int totalVueltas, String fecha) {
        this.id = id;
        this.patronId = patronId;
        this.nombrePatron = nombrePatron;
        this.totalVueltas = totalVueltas;
        this.fecha = fecha;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getPatronId() { return patronId; }
    public void setPatronId(int patronId) { this.patronId = patronId; }

    public String getNombrePatron() { return nombrePatron; }
    public void setNombrePatron(String nombrePatron) { this.nombrePatron = nombrePatron; }

    public int getTotalVueltas() { return totalVueltas; }
    public void setTotalVueltas(int totalVueltas) { this.totalVueltas = totalVueltas; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}