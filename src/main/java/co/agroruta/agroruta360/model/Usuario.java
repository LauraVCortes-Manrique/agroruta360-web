package co.agroruta.agroruta360.model;

/**
 * Usuario de AgroRuta360 (productor, transportador, comprador o coordinador).
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class Usuario {

    private final long idUsuario;
    private final String nombreCompleto;
    private final String correo;
    private final RolUsuario rol;
    private final String municipio;

    /**
     * Crea un usuario con todos sus datos.
     *
     * @param idUsuario      identificador en la base de datos
     * @param nombreCompleto nombre de la persona o empresa
     * @param correo         correo electrónico
     * @param rol            rol dentro de la plataforma
     * @param municipio      municipio donde opera
     */
    public Usuario(long idUsuario, String nombreCompleto, String correo, RolUsuario rol, String municipio) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.rol = rol;
        this.municipio = municipio;
    }

    /**
     * Devuelve el identificador.
     *
     * @return identificador del usuario
     */
    public long getIdUsuario() {
        return idUsuario;
    }

    /**
     * Devuelve el nombre.
     *
     * @return nombre completo
     */
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /**
     * Devuelve el correo.
     *
     * @return correo electrónico
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Devuelve el rol.
     *
     * @return rol del usuario
     */
    public RolUsuario getRol() {
        return rol;
    }

    /**
     * Devuelve el municipio.
     *
     * @return municipio donde opera
     */
    public String getMunicipio() {
        return municipio;
    }
}
