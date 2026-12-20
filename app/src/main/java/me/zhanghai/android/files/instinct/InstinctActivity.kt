package me.zhanghai.android.files.instinct

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class InstinctActivity : me.zhanghai.android.files.app.AppActivity() {

    private lateinit var tvEstadoBandera: TextView
    private lateinit var tvOrigen: TextView
    private lateinit var tvError: TextView
    private lateinit var rvOrdenes: RecyclerView
    private lateinit var rvRecibos: RecyclerView
    private lateinit var ordenesAdapter: OrdenesAdapter
    private lateinit var recibosAdapter: RecibosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(construirLayout())

        ordenesAdapter = OrdenesAdapter()
        recibosAdapter = RecibosAdapter()

        rvOrdenes.layoutManager = LinearLayoutManager(this)
        rvOrdenes.adapter = ordenesAdapter

        rvRecibos.layoutManager = LinearLayoutManager(this)
        rvRecibos.adapter = recibosAdapter

        refrescar(forzarRed = false)
    }

    private fun construirLayout(): View {
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        val tvTitulo = TextView(this).apply {
            text = "Instinct · Cola y recibos"
            textSize = 20f
        }
        root.addView(tvTitulo)

        tvEstadoBandera = TextView(this).apply {
            text = "Borrado: APAGADO (bandera de compilación)"
            setPadding(0, pad / 2, 0, 4)
        }
        root.addView(tvEstadoBandera)

        tvOrigen = TextView(this).apply {
            text = "Origen: cargando..."
            textSize = 12f
        }
        root.addView(tvOrigen)

        tvError = TextView(this).apply {
            visibility = View.GONE
            textSize = 12f
            setPadding(0, 4, 0, 4)
        }
        root.addView(tvError)

        val filaBotones = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, pad / 2, 0, pad / 2)
        }
        val btnActualizar = Button(this).apply {
            text = "Consultar cola"
            setOnClickListener { refrescar(forzarRed = true) }
        }
        val btnPrueba30 = Button(this).apply {
            text = "Prueba 30 min"
            setOnClickListener {
                GuardianConfig.activarModoPrueba30Min(this@InstinctActivity)
                Toast.makeText(
                    this@InstinctActivity,
                    "Modo prueba activo 30 min (sin borrar)",
                    Toast.LENGTH_SHORT
                ).show()
                refrescar(forzarRed = false)
            }
        }
        val btnGuardian = Button(this).apply {
            text = "Perro guardián"
            setOnClickListener {
                startActivity(Intent(this@InstinctActivity, GuardianAjustesActivity::class.java))
            }
        }
        val btnPermiso = Button(this).apply {
            text = "Todos los archivos"
            setOnClickListener { abrirAjustesTodosLosArchivos() }
        }
        filaBotones.addView(btnActualizar)
        filaBotones.addView(btnPrueba30)
        filaBotones.addView(btnGuardian)
        filaBotones.addView(btnPermiso)
        root.addView(filaBotones)

        root.addView(TextView(this).apply {
            text = "Órdenes"
            textSize = 16f
            setPadding(0, pad / 2, 0, 4)
        })
        rvOrdenes = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(rvOrdenes)

        root.addView(TextView(this).apply {
            text = "Historial de recibos"
            textSize = 16f
            setPadding(0, pad / 2, 0, 4)
        })
        rvRecibos = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(rvRecibos)

        return root
    }

    private fun abrirAjustesTodosLosArchivos() {
        val intent = Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            Uri.parse("package:$packageName")
        )
        runCatching { startActivity(intent) }
            .onFailure {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
    }

    private fun refrescar(forzarRed: Boolean) {
        val pruebaTxt = if (GuardianConfig.modoPrueba30MinActivo(this)) " · Prueba 30m ACTIVA" else ""
        tvEstadoBandera.text = "Borrado: APAGADO$pruebaTxt · Umbral ${GuardianConfig.obtenerUmbralEspacioPct(this)}%"

        lifecycleScope.launch {
            val estado = InstinctRepositorio.cargarEstado(this@InstinctActivity, forzarRed)
            tvOrigen.text = "Origen: ${estado.origen}"
            if (estado.error != null) {
                tvError.visibility = View.VISIBLE
                tvError.text = "Aviso: ${estado.error}"
            } else {
                tvError.visibility = View.GONE
            }
            ordenesAdapter.submit(estado.ordenes)
            recibosAdapter.submit(estado.recibos)
        }
    }

    private class OrdenesAdapter : RecyclerView.Adapter<OrdenesAdapter.VH>() {
        private var items: List<OrdenInstinct> = emptyList()
        fun submit(nuevos: List<OrdenInstinct>) {
            items = nuevos
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val tv = TextView(parent.context).apply {
                setPadding(16, 12, 16, 12)
                textSize = 14f
            }
            return VH(tv)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val o = items[position]
            val cad = o.caducaEn?.let { " · caduca: $it" } ?: ""
            val mot = o.motivo?.let { "\nMotivo: $it" } ?: ""
            holder.tv.text = "[${o.estado.uppercase()}] ${o.id} — ${o.regla}$cad$mot"
        }

        override fun getItemCount(): Int = items.size
        class VH(val tv: TextView) : RecyclerView.ViewHolder(tv)
    }

    private class RecibosAdapter : RecyclerView.Adapter<RecibosAdapter.VH>() {
        private var items: List<ReciboInstinct> = emptyList()
        fun submit(nuevos: List<ReciboInstinct>) {
            items = nuevos
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val tv = TextView(parent.context).apply {
                setPadding(16, 12, 16, 12)
                textSize = 14f
            }
            return VH(tv)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val r = items[position]
            val tam = Formatter.formatShortFileSize(holder.tv.context, r.bytesLiberados)
            val det = r.detalle?.let { "\n$it" } ?: ""
            holder.tv.text =
                "Orden ${r.ordenId} (${r.hora}) · ${r.archivos} archivos · $tam · saltados: ${r.saltados} · fallidos: ${r.fallidos}$det"
        }

        override fun getItemCount(): Int = items.size
        class VH(val tv: TextView) : RecyclerView.ViewHolder(tv)
    }
}
