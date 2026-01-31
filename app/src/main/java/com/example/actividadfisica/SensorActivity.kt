package com.example.actividadfisica
// Paquete donde está esta Activity.

// ---------------------------------------------------------------------------
// IMPORTACIONES NECESARIAS
// ---------------------------------------------------------------------------
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * SensorActivity - Sesión en Tiempo Real
 * --------------------------------------
 * Esta Activity:
 *   - Usa el sensor acelerómetro para detectar el nivel de movimiento.
 *   - Muestra en pantalla frases como "Sin movimiento", "Movimiento suave", "Movimiento intenso".
 *   - Cambia el color del fondo según el nivel de actividad detectado.
 *   - Implementa SensorEventListener para escuchar los datos del acelerómetro.
 */
class SensorActivity : AppCompatActivity(), SensorEventListener {

    // -----------------------------------------------------------------------
    // VARIABLES DE LA INTERFAZ
    // -----------------------------------------------------------------------
    private lateinit var layoutFondo: LinearLayout     // Layout principal (para cambiar color)
    private lateinit var tvMovimiento: TextView        // Texto con el nivel de movimiento
    private lateinit var tvIntensidad: TextView        // Valor numérico de intensidad
    private lateinit var btnFinalizar: Button          // Botón para cerrar la actividad

    // -----------------------------------------------------------------------
    // VARIABLES DEL SENSOR
    // -----------------------------------------------------------------------
    // SensorManager gestiona los sensores del dispositivo.
    private lateinit var sensorManager: SensorManager

    // Objeto que representa el acelerómetro. Puede ser null si no existe.
    private var accelerometer: Sensor? = null

    // -----------------------------------------------------------------------
    // VARIABLES PARA CALCULAR LA INTENSIDAD DEL MOVIMIENTO
    // -----------------------------------------------------------------------
    private var lastAcceleration = 0f      // Aceleración de la lectura anterior
    private var currentAcceleration = 0f   // Aceleración de la lectura actual
    private var shakeIntensity = 0f        // Diferencia calculada (intensidad del movimiento)

    // -----------------------------------------------------------------------
    // onCreate
    // - Inicializa la interfaz y configura el sensor acelerómetro.
    // -----------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor)

        // -------------------------------------------------------------------
        // VINCULACIÓN DE VISTAS
        // -------------------------------------------------------------------
        layoutFondo = findViewById(R.id.layoutFondo)
        tvMovimiento = findViewById(R.id.tvMovimiento)
        tvIntensidad = findViewById(R.id.tvIntensidad)
        btnFinalizar = findViewById(R.id.btnFinalizar)

        // -------------------------------------------------------------------
        // CONFIGURACIÓN DEL SENSOR
        // - Obtenemos el SensorManager del sistema.
        // - Obtenemos el acelerómetro (TYPE_ACCELEROMETER).
        // - Inicializamos los valores de aceleración con la gravedad terrestre.
        // -------------------------------------------------------------------
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Inicializamos con la gravedad (~9.8 m/s²) para evitar lecturas exageradas al inicio.
        currentAcceleration = SensorManager.GRAVITY_EARTH
        lastAcceleration = SensorManager.GRAVITY_EARTH

        // -------------------------------------------------------------------
        // LISTENER DEL BOTÓN FINALIZAR
        // Cierra esta Activity y vuelve a la anterior.
        // -------------------------------------------------------------------
        btnFinalizar.setOnClickListener {
            Toast.makeText(this, "Sesión finalizada", Toast.LENGTH_SHORT).show()
            finish() // Cierra esta Activity
        }
    }

    // -----------------------------------------------------------------------
    // onSensorChanged
    // - Se ejecuta automáticamente cada vez que llega una nueva lectura.
    // - Calcula la intensidad del movimiento y actualiza la UI.
    // -----------------------------------------------------------------------
    override fun onSensorChanged(evento: SensorEvent) {

        // Verificamos que el evento proviene del acelerómetro
        if (evento.sensor.type == Sensor.TYPE_ACCELEROMETER) {

            // 1) Lectura de los valores X, Y, Z del acelerómetro
            val x = evento.values[0]
            val y = evento.values[1]
            val z = evento.values[2]

            // 2) Cálculo del módulo del vector de aceleración: |a| = √(x² + y² + z²)
            val acceleration = sqrt(x * x + y * y + z * z)

            // 3) Guardamos la lectura anterior y actualizamos con la nueva
            lastAcceleration = currentAcceleration
            currentAcceleration = acceleration

            // 4) Calculamos la diferencia (delta) entre lecturas
            val delta = currentAcceleration - lastAcceleration
            shakeIntensity = abs(delta)

            // 5) Mostramos el valor numérico de intensidad
            tvIntensidad.text = String.format("Intensidad: %.2f", shakeIntensity)

            // 6) Clasificamos el nivel de movimiento y actualizamos UI
            actualizarNivelMovimiento(shakeIntensity)
        }
    }

    // -----------------------------------------------------------------------
    // actualizarNivelMovimiento
    // - Clasifica la intensidad en niveles y actualiza el texto y color.
    // -----------------------------------------------------------------------
    private fun actualizarNivelMovimiento(intensidad: Float) {

        when {
            // SIN MOVIMIENTO: intensidad muy baja
            intensidad < 0.5f -> {
                tvMovimiento.text = "Sin movimiento"
                layoutFondo.setBackgroundColor(Color.parseColor("#E0E0E0")) // Gris claro
            }

            // MOVIMIENTO SUAVE: intensidad baja-media
            intensidad < 2f -> {
                tvMovimiento.text = "Movimiento suave"
                layoutFondo.setBackgroundColor(Color.parseColor("#A5D6A7")) // Verde claro
            }

            // MOVIMIENTO MODERADO: intensidad media
            intensidad < 5f -> {
                tvMovimiento.text = "Movimiento moderado"
                layoutFondo.setBackgroundColor(Color.parseColor("#FFF59D")) // Amarillo claro
            }

            // MOVIMIENTO INTENSO: intensidad alta
            else -> {
                tvMovimiento.text = "Movimiento intenso"
                layoutFondo.setBackgroundColor(Color.parseColor("#EF9A9A")) // Rojo claro
            }
        }
    }

    // -----------------------------------------------------------------------
    // onAccuracyChanged
    // - Método requerido por SensorEventListener.
    // - No lo usamos, pero debe existir para implementar la interfaz.
    // -----------------------------------------------------------------------
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se requiere implementación para este proyecto
    }

    // -----------------------------------------------------------------------
    // onResume
    // - Cuando la Activity vuelve a estar visible, registramos el listener.
    // - Esto activa la recepción de datos del acelerómetro.
    // -----------------------------------------------------------------------
    override fun onResume() {
        super.onResume()

        accelerometer?.also { sensor ->
            sensorManager.registerListener(
                this,                         // Listener (esta Activity)
                sensor,                       // Sensor a escuchar
                SensorManager.SENSOR_DELAY_UI // Frecuencia adecuada para actualizar UI
            )
        }
    }

    // -----------------------------------------------------------------------
    // onPause
    // - Cuando la Activity deja de estar visible, dejamos de escuchar.
    // - Esto ahorra batería y evita lecturas innecesarias.
    // -----------------------------------------------------------------------
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
}