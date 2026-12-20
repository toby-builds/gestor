package me.zhanghai.android.files.instinct

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class GuardianAjustesActivity : me.zhanghai.android.files.app.AppActivity() {

    private lateinit var etPermitidas: EditText
    private lateinit var etIntocablesExtra: EditText
    private lateinit var tvFijas: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(construirLayout())
        cargarValores()
    }

    private fun construirLayout(): View {
        val pad = (16 * resources.displayMetrics.density).toInt()
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        scroll.addView(root)

        root.addView(TextView(this).apply {
            text = "Perro guardián · Carpetas"
            textSize = 20f
        })

        root.addView(TextView(this).apply {
            text = "Borrado: APAGADO por bandera. El perro guardián bloquea cualquier ruta fuera de permitidas o dentro de intocables."
            setPadding(0, pad / 2, 0, pad / 2)
        })

        tvFijas = TextView(this).apply {
            textSize = 12f
            setPadding(0, 0, 0, pad / 2)
        }
        root.addView(tvFijas)

        root.addView(TextView(this).apply {
            text = "Carpetas permitidas (una ruta por línea)"
            setPadding(0, pad / 2, 0, 4)
        })
        etPermitidas = EditText(this).apply {
            minLines = 5
        }
        root.addView(etPermitidas)

        root.addView(TextView(this).apply {
            text = "Intocables adicionales (una ruta por línea)"
            setPadding(0, pad / 2, 0, 4)
        })
        etIntocablesExtra = EditText(this).apply {
            minLines = 4
        }
        root.addView(etIntocablesExtra)

        val btnGuardar = Button(this).apply {
            text = "Guardar reglas"
            setOnClickListener { guardarValores() }
        }
        val btnRestaurar = Button(this).apply {
            text = "Restaurar por defecto"
            setOnClickListener {
                GuardianConfig.guardarPermitidas(
                    this@GuardianAjustesActivity,
                    GuardianConfig.carpetasPermitidasPorDefecto
                )
                GuardianConfig.guardarIntocablesExtra(this@GuardianAjustesActivity, emptySet())
                cargarValores()
                Toast.makeText(this@GuardianAjustesActivity, "Reglas restauradas", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(btnGuardar)
        root.addView(btnRestaurar)

        return scroll
    }

    private fun cargarValores() {
        tvFijas.text = "Intocables fijas (no editables):\n" +
            GuardianConfig.carpetasIntocablesSiempre.joinToString("\n") { "• $it" }
        etPermitidas.setText(GuardianConfig.obtenerPermitidas(this).joinToString("\n"))
        etIntocablesExtra.setText(GuardianConfig.obtenerIntocablesExtra(this).joinToString("\n"))
    }

    private fun guardarValores() {
        val permitidas = etPermitidas.text.toString()
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()

        val intocablesExtra = etIntocablesExtra.text.toString()
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()

        GuardianConfig.guardarPermitidas(this, permitidas)
        GuardianConfig.guardarIntocablesExtra(this, intocablesExtra)
        cargarValores()
        Toast.makeText(this, "Reglas del perro guardián guardadas", Toast.LENGTH_SHORT).show()
    }
}
