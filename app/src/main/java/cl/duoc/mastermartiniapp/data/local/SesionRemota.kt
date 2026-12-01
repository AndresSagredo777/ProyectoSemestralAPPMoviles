package cl.duoc.mastermartiniapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import cl.duoc.mastermartiniapp.network.TokenProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Guarda el token del servidor en DataStore (y en memoria para el interceptor).
 *
 * El token es la prueba de que la persona inició sesión: viaja en cada petición
 * como `Authorization: Bearer`. Se borra al cerrar sesión o cuando el servidor
 * responde 401.
 */
class SesionRemota(context: Context) {

    private val dataStore = context.applicationContext.appDataStore

    private val preferencias: Flow<androidx.datastore.preferences.core.Preferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }

    /** Token actual, o null si no hay sesión. */
    val token: Flow<String?> = preferencias.map { prefs -> prefs[CLAVE_TOKEN] }

    /** Correo y rol que el servidor asoció al token. */
    val rol: Flow<String?> = preferencias.map { prefs -> prefs[CLAVE_ROL] }

    /** Copia el token de DataStore a memoria al abrir la app. */
    suspend fun hidratar() {
        TokenProvider.actualizar(preferencias.first()[CLAVE_TOKEN])
    }

    suspend fun guardar(token: String, correo: String, rol: String, idCredencial: Long?) {
        dataStore.edit { prefs ->
            prefs[CLAVE_TOKEN] = token
            prefs[CLAVE_CORREO] = correo
            prefs[CLAVE_ROL] = rol
            if (idCredencial != null) {
                prefs[CLAVE_ID_CREDENCIAL] = idCredencial.toString()
            } else {
                prefs.remove(CLAVE_ID_CREDENCIAL)
            }
        }
        TokenProvider.actualizar(token)
    }

    suspend fun limpiar() {
        dataStore.edit { prefs ->
            prefs.remove(CLAVE_TOKEN)
            prefs.remove(CLAVE_CORREO)
            prefs.remove(CLAVE_ROL)
            prefs.remove(CLAVE_ID_CREDENCIAL)
        }
        TokenProvider.actualizar(null)
    }

    private companion object {
        val CLAVE_TOKEN = stringPreferencesKey("sesion_servidor_token")
        val CLAVE_CORREO = stringPreferencesKey("sesion_servidor_correo")
        val CLAVE_ROL = stringPreferencesKey("sesion_servidor_rol")
        val CLAVE_ID_CREDENCIAL = stringPreferencesKey("sesion_servidor_id_credencial")
    }
}
