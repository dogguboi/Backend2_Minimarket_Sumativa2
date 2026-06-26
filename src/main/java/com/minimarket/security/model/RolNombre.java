package com.minimarket.security.model;

/**
 * Constantes con los nombres de los roles soportados por el sistema.
 * <p>
 * Estos valores deben coincidir exactamente con el campo {@code nombre} de la
 * entidad {@link com.minimarket.entity.Rol}, ya que {@link com.minimarket.security.model.CustomUserDetails}
 * construye los {@code GrantedAuthority} a partir de ese nombre, sin agregar
 * el prefijo {@code ROLE_}. Por eso, en la configuración de seguridad y en las
 * pruebas se utiliza {@code hasAuthority(...)} en vez de {@code hasRole(...)}.
 */
public final class RolNombre {

    public static final String ADMIN = "ADMIN";
    public static final String CAJERO = "CAJERO";
    public static final String CLIENTE = "CLIENTE";

    private RolNombre() {
        // Clase utilitaria: no se permite instanciar.
    }
}
