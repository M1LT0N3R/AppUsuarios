package com.m1lt0n3r.appusuarios.data

import com.m1lt0n3r.appusuarios.model.Rol
import com.m1lt0n3r.appusuarios.model.Usuario
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Acceso a la tabla `perfiles`. Es lo único que habla con la base de datos. */
class UsuariosRepository(
    private val client: SupabaseClient = SupabaseProvider.client
) {
    private val tabla = "perfiles"
    private val columnas = Columns.list("id", "nombre", "correo", "rol")

    suspend fun obtenerPorId(id: String): Result<Usuario> = resultado {
        client.from(tabla)
            .select(columnas) { filter { eq("id", id) } }
            .decodeSingle<PerfilDto>()
            .toUsuario()
    }

    suspend fun listar(): Result<List<Usuario>> = resultado {
        client.from(tabla)
            .select(columnas) { order("nombre", Order.ASCENDING) }
            .decodeList<PerfilDto>()
            .map { it.toUsuario() }
    }

    suspend fun actualizar(id: String, nombre: String, rol: Rol): Result<Usuario> = resultado {
        client.from(tabla)
            .update(PerfilUpdateDto(nombre = nombre, rol = rol.name)) {
                select(columnas)
                filter { eq("id", id) }
            }
            .decodeSingle<PerfilDto>() // falla si RLS no dejó actualizar ninguna fila
            .toUsuario()
    }

    suspend fun eliminar(id: String): Result<Unit> = resultado {
        client.postgrest.rpc(
            "eliminar_usuario",
            buildJsonObject { put("p_id", id) }
        )
        Unit
    }
}