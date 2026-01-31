package com.example.actividadfisica
// Paquete donde vive este adapter dentro del proyecto.

// ---------------------------------------------------------------------------
// IMPORTACIONES NECESARIAS PARA EL ADAPTER
// ---------------------------------------------------------------------------
import android.view.LayoutInflater   // Para inflar (convertir) el XML en una View real
import android.view.View             // Clase base para cualquier elemento visual
import android.view.ViewGroup        // Contenedor padre de las vistas
import android.widget.TextView       // Para mostrar texto
import androidx.recyclerview.widget.RecyclerView // RecyclerView + ViewHolder
import model.ActivitySession

// ---------------------------------------------------------------------------
// ADAPTER DEL RECYCLERVIEW
// - items es una lista mutable que contiene las sesiones de actividad física.
// - RecyclerView.Adapter requiere indicar qué ViewHolder utiliza (VH).
// ---------------------------------------------------------------------------
class ActivitySessionAdapter(
    private val items: MutableList<ActivitySession> = mutableListOf()
    // Lista que almacena los datos a mostrar. Comienza vacía.
    // Se puede modificar con add(), clear(), etc.
) : RecyclerView.Adapter<ActivitySessionAdapter.VH>() {
    // La clase hereda de RecyclerView.Adapter y usa el ViewHolder "VH".

    // -----------------------------------------------------------------------
    // VIEWHOLDER (VH)
    // - Representa una FILA del RecyclerView.
    // - Guarda las referencias a las vistas del layout del ítem (item_session.xml)
    //   para NO llamar a findViewById repetidamente → mejora el rendimiento.
    // -----------------------------------------------------------------------
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {

        // Accedemos a las vistas del layout item_session.xml usando sus IDs
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)       // Nombre de la actividad
        val tvDuracion: TextView = itemView.findViewById(R.id.tvDuracion)   // Duración en minutos
        val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora) // Fecha y hora
        val tvTipo: TextView = itemView.findViewById(R.id.tvTipo)           // Tipo de actividad
    }

    // -----------------------------------------------------------------------
    // onCreateViewHolder
    // - Se llama SOLO cuando el RecyclerView necesita crear una vista nueva.
    // - Infla (convierte) item_session.xml en una View real.
    // - Crea un ViewHolder (VH) que guardará las vistas internas.
    // -----------------------------------------------------------------------
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {

        // LayoutInflater: convierte un XML en un objeto View.
        val view = LayoutInflater
            .from(parent.context) // Usamos el contexto del RecyclerView
            .inflate(
                R.layout.item_session,  // El layout XML que define UNA FILA
                parent,                 // El padre donde vivirá esta vista (RecyclerView)
                false                   // false → NO añadir al padre todavía (lo hace RecyclerView)
            )

        // Devolvemos un ViewHolder con la vista ya inflada.
        return VH(view)
    }

    // -----------------------------------------------------------------------
    // onBindViewHolder
    // - Se llama cada vez que una fila debe "dibujarse" con datos reales.
    // - Aquí "pintamos" el modelo ActivitySession en la vista.
    // - holder → contiene las vistas (TextViews)
    // - position → índice del elemento en la lista
    // -----------------------------------------------------------------------
    override fun onBindViewHolder(holder: VH, position: Int) {

        // Obtenemos el objeto ActivitySession de esa posición
        val item = items[position]

        // Actualizamos la fila con los datos
        holder.tvNombre.text = item.nombre                    // Nombre de la actividad
        holder.tvDuracion.text = "${item.duracion} min"       // Duración con unidad
        holder.tvFechaHora.text = item.fechaHora              // Fecha y hora del registro
        holder.tvTipo.text = item.tipo                        // Tipo de actividad
    }

    // -----------------------------------------------------------------------
    // getItemCount
    // - Devuelve cuántos elementos hay en la lista.
    // - El RecyclerView lo usa para saber cuántas filas debe mostrar.
    // -----------------------------------------------------------------------
    override fun getItemCount(): Int = items.size

    // -----------------------------------------------------------------------
    // submitList
    // - Método para actualizar la lista completa de datos.
    // - Limpia la lista actual, añade los nuevos elementos y notifica cambios.
    // - notifyDataSetChanged() avisa al RecyclerView de que debe redibujar todo.
    // -----------------------------------------------------------------------
    fun submitList(newItems: List<ActivitySession>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    // -----------------------------------------------------------------------
    // addItem
    // - Método para añadir un solo elemento a la lista.
    // - notifyItemInserted() es más eficiente que notifyDataSetChanged()
    //   porque solo actualiza la nueva fila, no todo el RecyclerView.
    // -----------------------------------------------------------------------
    fun addItem(session: ActivitySession) {
        items.add(session)
        notifyItemInserted(items.size - 1)
    }
}