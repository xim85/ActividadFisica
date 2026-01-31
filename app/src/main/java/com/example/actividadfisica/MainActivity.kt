package com.example.actividadfisica
// Paquete principal de la aplicación.

// ---------------------------------------------------------------------------
// IMPORTACIONES NECESARIAS
// ---------------------------------------------------------------------------
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import model.ActivitySession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * MainActivity - Pantalla de Registro de Actividad
 * ------------------------------------------------
 * Esta Activity permite al usuario:
 *   - Escribir el nombre de una actividad física.
 *   - Introducir la duración estimada en minutos.
 *   - Seleccionar el tipo de actividad desde un Spinner.
 *   - Guardar la sesión y verla en un RecyclerView.
 *   - Navegar a la pantalla de "Sesión en tiempo real" (SensorActivity).
 */
class MainActivity : AppCompatActivity() {

    // -----------------------------------------------------------------------
    // VARIABLES DE LA INTERFAZ
    // -----------------------------------------------------------------------
    private lateinit var etNombreActividad: EditText   // Campo para el nombre
    private lateinit var etDuracion: EditText          // Campo para la duración
    private lateinit var spinnerTipo: Spinner          // Spinner para el tipo
    private lateinit var btnGuardar: Button            // Botón guardar
    private lateinit var btnIniciarSesion: Button      // Botón para ir a SensorActivity
    private lateinit var rvSesiones: RecyclerView      // RecyclerView de sesiones

    // Adapter que gestiona los datos del RecyclerView
    private lateinit var adapter: ActivitySessionAdapter

    // Lista mutable para almacenar las sesiones registradas
    private val listaSesiones = mutableListOf<ActivitySession>()

    // -----------------------------------------------------------------------
    // onCreate
    // - Método del ciclo de vida que se ejecuta al crear la Activity.
    // - Aquí inicializamos la interfaz y configuramos los listeners.
    // -----------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // -------------------------------------------------------------------
        // VINCULACIÓN DE VISTAS
        // Conectamos las variables con los elementos del layout XML.
        // -------------------------------------------------------------------
        etNombreActividad = findViewById(R.id.etNombreActividad)
        etDuracion = findViewById(R.id.etDuracion)
        spinnerTipo = findViewById(R.id.spinnerTipo)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        rvSesiones = findViewById(R.id.rvSesiones)

        // -------------------------------------------------------------------
        // CONFIGURACIÓN DEL SPINNER
        // Creamos un ArrayAdapter con los tipos de actividad disponibles.
        // -------------------------------------------------------------------
        val tiposActividad = arrayOf("Cardio", "Fuerza", "Flexibilidad", "Deportes", "Otro")
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,          // Layout por defecto para el ítem
            tiposActividad
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTipo.adapter = spinnerAdapter

        // -------------------------------------------------------------------
        // CONFIGURACIÓN DEL RECYCLERVIEW
        // - LinearLayoutManager: muestra los elementos en lista vertical.
        // - Adapter: gestiona los datos y las vistas de cada fila.
        // -------------------------------------------------------------------
        adapter = ActivitySessionAdapter()
        rvSesiones.layoutManager = LinearLayoutManager(this)
        rvSesiones.adapter = adapter

        // -------------------------------------------------------------------
        // LISTENER DEL BOTÓN GUARDAR
        // Valida la entrada y añade una nueva sesión al RecyclerView.
        // -------------------------------------------------------------------
        btnGuardar.setOnClickListener {
            guardarActividad()
        }

        // -------------------------------------------------------------------
        // LISTENER DEL BOTÓN INICIAR SESIÓN
        // Navega a SensorActivity para la sesión en tiempo real.
        // -------------------------------------------------------------------
        btnIniciarSesion.setOnClickListener {
            val intent = Intent(this, SensorActivity::class.java)
            startActivity(intent)
        }
    }

    // -----------------------------------------------------------------------
    // guardarActividad
    // - Valida los campos de entrada (nombre y duración).
    // - Crea un objeto ActivitySession con la fecha/hora actual.
    // - Añade la sesión al adapter y limpia los campos.
    // -----------------------------------------------------------------------
    private fun guardarActividad() {

        // Obtenemos los valores de los campos
        val nombre = etNombreActividad.text.toString().trim()
        val duracionTexto = etDuracion.text.toString().trim()
        val tipoSeleccionado = spinnerTipo.selectedItem.toString()

        // -------------------------------------------------------------------
        // VALIDACIÓN DEL NOMBRE
        // El campo no puede estar vacío.
        // -------------------------------------------------------------------
        if (nombre.isEmpty()) {
            etNombreActividad.error = "Introduce el nombre de la actividad"
            Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
            return
        }

        // -------------------------------------------------------------------
        // VALIDACIÓN DE LA DURACIÓN
        // - No puede estar vacío.
        // - Debe ser un número entero válido.
        // - Debe ser mayor que 0.
        // -------------------------------------------------------------------
        if (duracionTexto.isEmpty()) {
            etDuracion.error = "Introduce la duración"
            Toast.makeText(this, "La duración no puede estar vacía", Toast.LENGTH_SHORT).show()
            return
        }

        val duracion = duracionTexto.toIntOrNull()
        if (duracion == null) {
            etDuracion.error = "Introduce un número válido"
            Toast.makeText(this, "La duración debe ser un número", Toast.LENGTH_SHORT).show()
            return
        }

        if (duracion <= 0) {
            etDuracion.error = "La duración debe ser mayor a 0"
            Toast.makeText(this, "Introduce una duración válida", Toast.LENGTH_SHORT).show()
            return
        }

        // -------------------------------------------------------------------
        // OBTENER FECHA Y HORA ACTUAL
        // Usamos SimpleDateFormat para formatear la fecha actual.
        // -------------------------------------------------------------------
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fechaHoraActual = formatoFecha.format(Date())

        // -------------------------------------------------------------------
        // CREAR OBJETO ActivitySession
        // -------------------------------------------------------------------
        val nuevaSesion = ActivitySession(
            nombre = nombre,
            duracion = duracion,
            fechaHora = fechaHoraActual,
            tipo = tipoSeleccionado
        )

        // -------------------------------------------------------------------
        // AÑADIR AL ADAPTER Y ACTUALIZAR UI
        // -------------------------------------------------------------------
        listaSesiones.add(nuevaSesion)
        adapter.addItem(nuevaSesion)

        // Mostramos confirmación
        Toast.makeText(this, "Actividad guardada: $nombre", Toast.LENGTH_SHORT).show()

        // Limpiamos los campos de entrada
        etNombreActividad.text.clear()
        etDuracion.text.clear()
        spinnerTipo.setSelection(0) // Volvemos al primer elemento del Spinner
    }
}