package co.agroruta.agroruta360.dao;

import co.agroruta.agroruta360.model.RolUsuario;
import co.agroruta.agroruta360.model.Usuario;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de usuarios necesarias para el módulo de pedidos.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public interface UsuarioDao {

    /**
     * Lista los usuarios de un rol.
     *
     * @param rol rol buscado
     * @return usuarios con ese rol, ordenados por nombre
     */
    List<Usuario> listarPorRol(RolUsuario rol);

    /**
     * Busca un usuario por su identificador.
     *
     * @param idUsuario identificador
     * @return el usuario, o vacío si no existe
     */
    Optional<Usuario> buscarPorId(long idUsuario);
}
