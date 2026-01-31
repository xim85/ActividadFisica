package model
// Paquete donde vive el modelo de datos de la aplicación.

/*
 * ActivitySession
 * ---------------
 * Data class que representa una sesión de actividad física registrada.
 * Contiene toda la información necesaria para mostrar en el RecyclerView.
 *
 * @param nombre     Nombre de la actividad (ej: "Correr", "Yoga", "Gimnasio")
 * @param duracion   Duración estimada en minutos
 * @param fechaHora  Fecha y hora en que se registró la sesión (formato String)
 * @param tipo       Tipo/categoría de la actividad (Cardio, Fuerza, Flexibilidad, etc.)
 */
data class ActivitySession(
    val nombre: String,
    val duracion: Int,
    val fechaHora: String,
    val tipo: String
)