package com.thor.technologiclabs

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThorTechnologyApp()
        }
    }
}

// =====================================================================
// CONFIGURACIÓN REMOTA
// La app lee config/thor-config.json desde GitHub. Si no hay conexión,
// usa la última copia guardada; si no existe, usa la integrada abajo.
// Solo se leen textos, números y colores. Nunca se ejecuta código remoto.
// =====================================================================

private const val CONFIG_URL =
    "https://raw.githubusercontent.com/storebossman72-ship-it/THOR-TECHNOLOGIC-LABS/main/config/thor-config.json"

data class ThorColors(
    val background: Color,
    val card: Color,
    val primary: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val warn: Color
)

data class Kpi(val label: String, val value: String, val demo: Boolean)
data class DemoRow(val title: String, val detail: String, val value: String)
data class ActivityItem(val title: String, val time: String)

data class ChartData(
    val title: String,
    val demo: Boolean,
    val labels: List<String>,
    val values: List<Int>
)

data class Section(
    val id: String,
    val title: String,
    val short: String,
    val tag: String,
    val subtitle: String,
    val enabled: Boolean,
    val rows: List<DemoRow>
)

data class ThorConfig(
    val version: Int,
    val banner: String,
    val colors: ThorColors,
    val kpis: List<Kpi>,
    val chart: ChartData,
    val modules: List<Section>,
    val activity: List<ActivityItem>
)

private val DefaultColors = ThorColors(
    background = Color(0xFF080D18),
    card = Color(0xFF111A2E),
    primary = Color(0xFF168BFF),
    accent = Color(0xFF22D3EE),
    text = Color(0xFFE4EAF2),
    muted = Color(0xFF8A97AD),
    warn = Color(0xFFFFB020)
)

private val LocalThor = compositionLocalOf { DefaultColors }

private fun colorOf(json: JSONObject?, key: String, fallback: Color): Color {
    val hex = json?.optString(key, "") ?: ""
    if (hex.isEmpty()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        fallback
    }
}

fun parseConfig(text: String): ThorConfig? {
    return try {
        val root = JSONObject(text)

        val theme = root.optJSONObject("theme")
        val colors = ThorColors(
            background = colorOf(theme, "background", DefaultColors.background),
            card = colorOf(theme, "card", DefaultColors.card),
            primary = colorOf(theme, "primary", DefaultColors.primary),
            accent = colorOf(theme, "accent", DefaultColors.accent),
            text = colorOf(theme, "text", DefaultColors.text),
            muted = colorOf(theme, "muted", DefaultColors.muted),
            warn = colorOf(theme, "warn", DefaultColors.warn)
        )

        val kpis = mutableListOf<Kpi>()
        val kpiArr = root.optJSONArray("kpis")
        if (kpiArr != null) {
            for (i in 0 until kpiArr.length()) {
                val k = kpiArr.getJSONObject(i)
                kpis.add(Kpi(k.optString("label"), k.optString("value"), k.optBoolean("demo", true)))
            }
        }

        val chartObj = root.optJSONObject("chart")
        val labels = mutableListOf<String>()
        val values = mutableListOf<Int>()
        if (chartObj != null) {
            val la = chartObj.optJSONArray("labels")
            val va = chartObj.optJSONArray("values")
            if (la != null) for (i in 0 until la.length()) labels.add(la.optString(i))
            if (va != null) for (i in 0 until va.length()) values.add(va.optInt(i))
        }
        val chart = ChartData(
            title = chartObj?.optString("title", "") ?: "",
            demo = chartObj?.optBoolean("demo", true) ?: true,
            labels = labels,
            values = values
        )

        val modules = mutableListOf<Section>()
        val modArr = root.optJSONArray("modules")
        if (modArr != null) {
            for (i in 0 until modArr.length()) {
                val m = modArr.getJSONObject(i)
                val rows = mutableListOf<DemoRow>()
                val rowArr = m.optJSONArray("rows")
                if (rowArr != null) {
                    for (j in 0 until rowArr.length()) {
                        val r = rowArr.getJSONObject(j)
                        rows.add(DemoRow(r.optString("title"), r.optString("detail"), r.optString("value")))
                    }
                }
                val title = m.optString("title")
                modules.add(
                    Section(
                        id = m.optString("id", "mod$i"),
                        title = title,
                        short = m.optString("short", title),
                        tag = m.optString("tag", title.take(2).uppercase()),
                        subtitle = m.optString("subtitle", ""),
                        enabled = m.optBoolean("enabled", true),
                        rows = rows
                    )
                )
            }
        }
        if (modules.isEmpty()) return null

        val activity = mutableListOf<ActivityItem>()
        val actArr = root.optJSONArray("activity")
        if (actArr != null) {
            for (i in 0 until actArr.length()) {
                val a = actArr.getJSONObject(i)
                activity.add(ActivityItem(a.optString("title"), a.optString("time")))
            }
        }

        ThorConfig(
            version = root.optInt("version", 1),
            banner = root.optString("banner", ""),
            colors = colors,
            kpis = kpis,
            chart = chart,
            modules = modules,
            activity = activity
        )
    } catch (e: Exception) {
        null
    }
}

private suspend fun fetchRemoteConfig(): String? = withContext(Dispatchers.IO) {
    try {
        val conn = URL(CONFIG_URL).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.useCaches = false
        if (conn.responseCode == 200) {
            conn.inputStream.bufferedReader().use { it.readText() }
        } else {
            null
        }
    } catch (e: Exception) {
        null
    }
}

// Copia integrada (misma que config/thor-config.json). Se usa si no hay red ni caché.
private const val DEFAULT_CONFIG_JSON = """
{
  "version": 1,
  "banner": "DATOS DEMOSTRATIVOS: información de ejemplo. Aún no hay backend ni integraciones conectadas.",
  "theme": {
    "background": "#080D18",
    "card": "#111A2E",
    "primary": "#168BFF",
    "accent": "#22D3EE",
    "text": "#E4EAF2",
    "muted": "#8A97AD",
    "warn": "#FFB020"
  },
  "kpis": [
    {
      "label": "Ventas",
      "value": "$ 12,450",
      "demo": true
    },
    {
      "label": "Gastos",
      "value": "$ 7,320",
      "demo": true
    },
    {
      "label": "Ganancias",
      "value": "$ 5,130",
      "demo": true
    },
    {
      "label": "Pedidos",
      "value": "18",
      "demo": true
    }
  ],
  "chart": {
    "title": "Ventas por mes",
    "demo": true,
    "labels": [
      "Ene",
      "Feb",
      "Mar",
      "Abr",
      "May",
      "Jun",
      "Jul"
    ],
    "values": [
      4,
      6,
      5,
      8,
      12,
      7,
      9
    ]
  },
  "modules": [
    {
      "id": "ventas",
      "title": "Ventas",
      "short": "Ventas",
      "tag": "VE",
      "subtitle": "Ingresos por ventas",
      "enabled": true,
      "rows": [
        {
          "title": "Venta de ejemplo A",
          "detail": "Cliente demo 1",
          "value": "$ 1,200"
        },
        {
          "title": "Venta de ejemplo B",
          "detail": "Cliente demo 2",
          "value": "$ 860"
        },
        {
          "title": "Venta de ejemplo C",
          "detail": "Cliente demo 3",
          "value": "$ 450"
        }
      ]
    },
    {
      "id": "gastos",
      "title": "Gastos",
      "short": "Gastos",
      "tag": "GA",
      "subtitle": "Egresos del negocio",
      "enabled": true,
      "rows": [
        {
          "title": "Gasto de ejemplo: servicios",
          "detail": "Mensual",
          "value": "$ 320"
        },
        {
          "title": "Gasto de ejemplo: publicidad",
          "detail": "Mensual",
          "value": "$ 500"
        },
        {
          "title": "Gasto de ejemplo: materiales",
          "detail": "Semanal",
          "value": "$ 210"
        }
      ]
    },
    {
      "id": "ganancias",
      "title": "Ganancias",
      "short": "Ganancias",
      "tag": "GN",
      "subtitle": "Ventas menos gastos",
      "enabled": true,
      "rows": [
        {
          "title": "Ventas (demo)",
          "detail": "Periodo de ejemplo",
          "value": "$ 12,450"
        },
        {
          "title": "Gastos (demo)",
          "detail": "Periodo de ejemplo",
          "value": "$ 7,320"
        },
        {
          "title": "Ganancia (demo)",
          "detail": "Ventas - Gastos",
          "value": "$ 5,130"
        }
      ]
    },
    {
      "id": "pedidos",
      "title": "Pedidos",
      "short": "Pedidos",
      "tag": "PE",
      "subtitle": "Seguimiento de pedidos",
      "enabled": true,
      "rows": [
        {
          "title": "Pedido demo #001",
          "detail": "Pendiente",
          "value": "$ 300"
        },
        {
          "title": "Pedido demo #002",
          "detail": "En proceso",
          "value": "$ 150"
        },
        {
          "title": "Pedido demo #003",
          "detail": "Entregado",
          "value": "$ 90"
        }
      ]
    },
    {
      "id": "inventario",
      "title": "Inventario",
      "short": "Inventario",
      "tag": "IN",
      "subtitle": "Existencias",
      "enabled": true,
      "rows": [
        {
          "title": "Producto demo A",
          "detail": "Stock de ejemplo",
          "value": "25 uds"
        },
        {
          "title": "Producto demo B",
          "detail": "Stock de ejemplo",
          "value": "4 uds"
        },
        {
          "title": "Producto demo C",
          "detail": "Stock de ejemplo",
          "value": "0 uds"
        }
      ]
    },
    {
      "id": "clientes",
      "title": "Clientes",
      "short": "Clientes",
      "tag": "CL",
      "subtitle": "Cartera de clientes",
      "enabled": true,
      "rows": [
        {
          "title": "Cliente demo 1",
          "detail": "Registro de ejemplo",
          "value": "Activo"
        },
        {
          "title": "Cliente demo 2",
          "detail": "Registro de ejemplo",
          "value": "Activo"
        },
        {
          "title": "Cliente demo 3",
          "detail": "Registro de ejemplo",
          "value": "Inactivo"
        }
      ]
    },
    {
      "id": "empleados",
      "title": "Empleados",
      "short": "Empleados",
      "tag": "EM",
      "subtitle": "Equipo de trabajo",
      "enabled": true,
      "rows": [
        {
          "title": "Empleado demo 1",
          "detail": "Rol de ejemplo",
          "value": "Activo"
        },
        {
          "title": "Empleado demo 2",
          "detail": "Rol de ejemplo",
          "value": "Activo"
        }
      ]
    },
    {
      "id": "agentes",
      "title": "Agentes de IA",
      "short": "Agentes IA",
      "tag": "IA",
      "subtitle": "Agentes especializados",
      "enabled": true,
      "rows": [
        {
          "title": "Agente administrador",
          "detail": "Sin conexión a un modelo de IA",
          "value": "No conectado"
        },
        {
          "title": "Agente de ventas",
          "detail": "Sin conexión a un modelo de IA",
          "value": "No conectado"
        },
        {
          "title": "Agente financiero",
          "detail": "Sin conexión a un modelo de IA",
          "value": "No conectado"
        },
        {
          "title": "Agente de marketing",
          "detail": "Sin conexión a un modelo de IA",
          "value": "No conectado"
        }
      ]
    },
    {
      "id": "automatizaciones",
      "title": "Automatizaciones",
      "short": "Automatiz.",
      "tag": "AU",
      "subtitle": "Flujos automáticos",
      "enabled": true,
      "rows": [
        {
          "title": "Recordatorio de cobro",
          "detail": "Plantilla de ejemplo",
          "value": "No activa"
        },
        {
          "title": "Aviso de stock bajo",
          "detail": "Plantilla de ejemplo",
          "value": "No activa"
        }
      ]
    },
    {
      "id": "alertas",
      "title": "Notificaciones y alertas",
      "short": "Alertas",
      "tag": "AL",
      "subtitle": "Avisos importantes",
      "enabled": true,
      "rows": [
        {
          "title": "Alerta demo: stock bajo",
          "detail": "Ejemplo",
          "value": "Aviso"
        },
        {
          "title": "Alerta demo: pedido pendiente",
          "detail": "Ejemplo",
          "value": "Aviso"
        }
      ]
    },
    {
      "id": "actividad",
      "title": "Actividad reciente",
      "short": "Actividad",
      "tag": "AC",
      "subtitle": "Últimos movimientos",
      "enabled": true,
      "rows": [
        {
          "title": "Actividad demo: venta registrada",
          "detail": "Ejemplo",
          "value": "Hoy"
        },
        {
          "title": "Actividad demo: cliente agregado",
          "detail": "Ejemplo",
          "value": "Ayer"
        }
      ]
    },
    {
      "id": "configuracion",
      "title": "Configuración",
      "short": "Ajustes",
      "tag": "AJ",
      "subtitle": "Ajustes de la plataforma",
      "enabled": true,
      "rows": [
        {
          "title": "Versión de la app",
          "detail": "THOR TECHNOLOGIC LABS",
          "value": "1.0"
        },
        {
          "title": "Servidor / backend",
          "detail": "Aún no existe",
          "value": "No conectado"
        },
        {
          "title": "Cuenta y empresa",
          "detail": "Aún no existe",
          "value": "Pendiente"
        }
      ]
    }
  ],
  "activity": [
    {
      "title": "Venta registrada (ejemplo)",
      "time": "Hoy"
    },
    {
      "title": "Cliente agregado (ejemplo)",
      "time": "Ayer"
    },
    {
      "title": "Pedido entregado (ejemplo)",
      "time": "Ayer"
    }
  ]
}
"""

// ---------- Navegación ----------

private const val ROUTE_WELCOME = "welcome"
private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_SECTION = "section/{id}"

@Composable
fun ThorTechnologyApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("thor_cache", Context.MODE_PRIVATE) }
    val defaultConfig = remember { parseConfig(DEFAULT_CONFIG_JSON)!! }
    val cachedConfig = remember { prefs.getString("config", null)?.let { parseConfig(it) } }

    var config by remember { mutableStateOf(cachedConfig ?: defaultConfig) }
    var source by remember {
        mutableStateOf(if (cachedConfig != null) "Copia guardada" else "Integrada en la app")
    }
    var lastCheck by remember { mutableStateOf("Consultando...") }
    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(refreshKey) {
        lastCheck = "Consultando..."
        val text = fetchRemoteConfig()
        if (text == null) {
            lastCheck = "Sin conexión o archivo no encontrado"
        } else {
            val parsed = parseConfig(text)
            if (parsed == null) {
                lastCheck = "Archivo con formato inválido"
            } else {
                config = parsed
                source = "Remota (GitHub)"
                lastCheck = "Actualizada correctamente"
                prefs.edit().putString("config", text).apply()
            }
        }
    }

    CompositionLocalProvider(LocalThor provides config.colors) {
        MaterialTheme {
            val navController = rememberNavController()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(config.colors.background)
                    .systemBarsPadding()
            ) {
                NavHost(navController = navController, startDestination = ROUTE_WELCOME) {
                    composable(ROUTE_WELCOME) {
                        WelcomeScreen(onStart = { navController.navigate(ROUTE_DASHBOARD) })
                    }
                    composable(ROUTE_DASHBOARD) {
                        DashboardScreen(
                            navController = navController,
                            config = config,
                            source = source,
                            lastCheck = lastCheck,
                            onRefresh = { refreshKey += 1 }
                        )
                    }
                    composable(ROUTE_SECTION) { entry ->
                        val id = entry.arguments?.getString("id")
                        val section = config.modules.firstOrNull { it.id == id }
                        if (section != null) {
                            SectionScreen(
                                section = section,
                                banner = config.banner,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- Pantallas ----------

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val t = LocalThor.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("THOR", color = t.text, fontSize = 38.sp, fontWeight = FontWeight.Black)
        Text("TECHNOLOGIC LABS", color = t.primary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "Inteligencia que transforma.",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Tu centro de control tecnológico", color = t.text)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(containerColor = t.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Iniciar plataforma")
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Versión 1.0 • Android", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun DemoBanner(text: String, compact: Boolean = false) {
    val t = LocalThor.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(t.warn.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
            .padding(if (compact) 8.dp else 12.dp)
    ) {
        Text(text, color = t.warn, fontSize = if (compact) 11.sp else 12.sp)
    }
}

@Composable
fun KpiCard(kpi: Kpi, modifier: Modifier = Modifier) {
    val t = LocalThor.current
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = t.card),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(kpi.label, color = t.muted, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(kpi.value, color = t.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (kpi.demo) {
                Text("demo", color = t.warn, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun ModuleButton(section: Section, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = LocalThor.current
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = t.card),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(t.primary.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    section.tag,
                    color = t.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                section.short,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SalesChartCard(chart: ChartData) {
    val t = LocalThor.current
    val maxValue = (chart.values.maxOrNull() ?: 1).coerceAtLeast(1).toFloat()
    val peakValue = chart.values.maxOrNull() ?: 0
    val peakIndex = chart.values.indexOf(peakValue)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = t.card),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(chart.title, color = Color.White, fontWeight = FontWeight.SemiBold)
            if (chart.demo) {
                Text("Gráfica de ejemplo (demo)", color = t.warn, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                chart.values.forEachIndexed { index, value ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((value.coerceAtLeast(0) / maxValue * 110f).dp)
                                .background(
                                    if (index == peakIndex) t.accent else t.primary.copy(alpha = 0.55f),
                                    RoundedCornerShape(
                                        topStart = 6.dp,
                                        topEnd = 6.dp,
                                        bottomStart = 0.dp,
                                        bottomEnd = 0.dp
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            chart.labels.getOrElse(index) { "" },
                            color = t.muted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color) {
    val t = LocalThor.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = t.muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun StatusCard(config: ThorConfig, source: String, lastCheck: String) {
    val t = LocalThor.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = t.card),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Estado de la plataforma", color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))
            InfoRow("Aplicación Android", "Activa", t.accent)
            InfoRow("Servidor / backend", "No conectado", t.warn)
            InfoRow("Agentes de IA", "No conectados", t.warn)
            InfoRow("Configuración en uso", source, t.accent)
            InfoRow("Versión de configuración", config.version.toString(), t.text)
            InfoRow("Última consulta", lastCheck, t.text)
        }
    }
}

@Composable
fun RecentActivityCard(items: List<ActivityItem>) {
    val t = LocalThor.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = t.card),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Actividad reciente", color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { InfoRow(it.title, it.time, t.text) }
        }
    }
}

@Composable
fun DashboardScreen(
    navController: NavHostController,
    config: ThorConfig,
    source: String,
    lastCheck: String,
    onRefresh: () -> Unit
) {
    val t = LocalThor.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("THOR", color = t.text, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text(
                    "Resumen empresarial",
                    color = t.primary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onRefresh) {
                Text("Actualizar", color = t.accent)
            }
        }
        if (config.banner.isNotEmpty()) {
            DemoBanner(text = config.banner, compact = true)
        }
        config.kpis.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { KpiCard(it, Modifier.weight(1f)) }
                if (pair.size < 2) Spacer(modifier = Modifier.weight(1f))
            }
        }
        if (config.chart.values.isNotEmpty()) {
            SalesChartCard(config.chart)
        }
        Text(
            "Módulos",
            color = t.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        config.modules.filter { it.enabled }.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { section ->
                    ModuleButton(
                        section = section,
                        onClick = { navController.navigate("section/${section.id}") },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        StatusCard(config, source, lastCheck)
        if (config.activity.isNotEmpty()) {
            RecentActivityCard(config.activity)
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun SectionScreen(section: Section, banner: String, onBack: () -> Unit) {
    val t = LocalThor.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("< Volver al panel", color = t.accent)
        }
        Text(section.title, color = t.text, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(section.subtitle, color = t.muted, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(10.dp))
        if (banner.isNotEmpty()) {
            DemoBanner(text = banner)
            Spacer(modifier = Modifier.height(10.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(section.rows) { row ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = t.card),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(row.detail, color = t.muted, fontSize = 12.sp)
                        }
                        Text(row.value, color = t.accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
