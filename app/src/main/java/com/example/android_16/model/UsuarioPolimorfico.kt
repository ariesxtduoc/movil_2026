package com.example.android_16.model

sealed class UsuarioSistema(open val perfil: Perfil) {

    abstract val rol: RolUsuario

    abstract fun tituloPanel(): String

    abstract fun descripcionPermisos(): String

    abstract fun puedeCrearOrden(): Boolean

    abstract fun puedeVerMetricas(): Boolean

    abstract fun puedeCambiarEstado(): Boolean

    abstract fun puedeEliminarOrden(): Boolean

    abstract fun puedeFirmarConformidad(): Boolean

    abstract fun filtrarOrdenesVisibles(
        ordenes: List<OrdenTrabajo>,
        soloPropias: Boolean = false
    ): List<OrdenTrabajo>

    data class Administrador(override val perfil: Perfil) : UsuarioSistema(perfil) {
        override val rol: RolUsuario = RolUsuario.ADMINISTRADOR

        override fun tituloPanel(): String = "Panel Administrador"

        override fun descripcionPermisos(): String = "Acceso total: gestión, métricas, reasignación y eliminación"

        override fun puedeCrearOrden(): Boolean = true

        override fun puedeVerMetricas(): Boolean = true

        override fun puedeCambiarEstado(): Boolean = true

        override fun puedeEliminarOrden(): Boolean = true

        override fun puedeFirmarConformidad(): Boolean = true

        override fun filtrarOrdenesVisibles(
            ordenes: List<OrdenTrabajo>,
            soloPropias: Boolean
        ): List<OrdenTrabajo> = ordenes
    }

    data class Supervisor(override val perfil: Perfil) : UsuarioSistema(perfil) {
        override val rol: RolUsuario = RolUsuario.SUPERVISOR

        override fun tituloPanel(): String = "Panel Supervisor"

        override fun descripcionPermisos(): String = "Supervisión operativa, métricas y reasignación de técnicos"

        override fun puedeCrearOrden(): Boolean = true

        override fun puedeVerMetricas(): Boolean = true

        override fun puedeCambiarEstado(): Boolean = true

        override fun puedeEliminarOrden(): Boolean = false

        override fun puedeFirmarConformidad(): Boolean = false

        override fun filtrarOrdenesVisibles(
            ordenes: List<OrdenTrabajo>,
            soloPropias: Boolean
        ): List<OrdenTrabajo> = ordenes
    }

    data class Tecnico(override val perfil: Perfil) : UsuarioSistema(perfil) {
        override val rol: RolUsuario = RolUsuario.TECNICO

        override fun tituloPanel(): String = "Panel Técnico"

        override fun descripcionPermisos(): String = "Solo órdenes asignadas a tu perfil"

        override fun puedeCrearOrden(): Boolean = true

        override fun puedeVerMetricas(): Boolean = false

        override fun puedeCambiarEstado(): Boolean = true

        override fun puedeEliminarOrden(): Boolean = false

        override fun puedeFirmarConformidad(): Boolean = false

        override fun filtrarOrdenesVisibles(
            ordenes: List<OrdenTrabajo>,
            soloPropias: Boolean
        ): List<OrdenTrabajo> {
            val idPerfil = perfil.id.trim()
            val nombrePerfil = perfil.nombre.trim()

            return ordenes.filter { orden ->
                val idOrden = orden.tecnicoId?.trim().orEmpty()
                val nombreOrden = orden.tecnicoNombre.trim()

                val coincideId = idPerfil.isNotEmpty() && idOrden.equals(idPerfil, ignoreCase = true)
                val coincideNombreSinId = idOrden.isEmpty() &&
                        nombrePerfil.isNotEmpty() &&
                        nombreOrden.equals(nombrePerfil, ignoreCase = true)

                coincideId || coincideNombreSinId
            }
        }
    }

    data class Cliente(override val perfil: Perfil) : UsuarioSistema(perfil) {
        override val rol: RolUsuario = RolUsuario.CLIENTE

        override fun tituloPanel(): String = "Panel Cliente"

        override fun descripcionPermisos(): String = "Consulta de órdenes y firma de conformidad"

        override fun puedeCrearOrden(): Boolean = false

        override fun puedeVerMetricas(): Boolean = false

        override fun puedeCambiarEstado(): Boolean = false

        override fun puedeEliminarOrden(): Boolean = false

        override fun puedeFirmarConformidad(): Boolean = true

        override fun filtrarOrdenesVisibles(
            ordenes: List<OrdenTrabajo>,
            soloPropias: Boolean
        ): List<OrdenTrabajo> = ordenes
    }
}

fun Perfil.aUsuarioSistema(): UsuarioSistema = when (rolEnum) {
    RolUsuario.ADMINISTRADOR -> UsuarioSistema.Administrador(this)
    RolUsuario.SUPERVISOR -> UsuarioSistema.Supervisor(this)
    RolUsuario.TECNICO -> UsuarioSistema.Tecnico(this)
    RolUsuario.CLIENTE -> UsuarioSistema.Cliente(this)
}