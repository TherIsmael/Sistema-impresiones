package src.conexion;

public class Usuario {
    private String id;
    private String nombreCompleto;
    private String rol; // "ADMINISTRADOR", "DOCENTE", "ALUMNO"
    private int hojasDisponibles;

    public Usuario(String id, String nombreCompleto, String rol, int hojasDisponibles) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.hojasDisponibles = hojasDisponibles;
    }

    public String getId() { return id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getRol() { return rol; }
    public int getHojasDisponibles() { return hojasDisponibles; }
    public void setHojasDisponibles(int hojasDisponibles) { this.hojasDisponibles = hojasDisponibles; }
}
