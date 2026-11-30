package com.thor.technologiclabs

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThorTechnologyApp()
        }
    }
}

private val ThorBackground = Color(0xFF080D18)
private val ThorCard = Color(0xFF111A2E)
private val ThorBlue = Color(0xFF168BFF)
private val ThorCyan = Color(0xFF22D3EE)
private val ThorSilver = Color(0xFFE4EAF2)
private val ThorMuted = Color(0xFF8A97AD)
private val ThorWarn = Color(0xFFFFB020)

// ---------- Datos DEMOSTRATIVOS (no son reales) ----------

data class DemoRow(val title: String, val detail: String, val value: String)

data class Section(
    val id: String,
    val title: String,
    val subtitle: String,
    val rows: List<DemoRow>
)

private val sections: List<Section> = listOf(
    Section(
        "ventas", "Ventas", "Ingresos por ventas",
        listOf(
            DemoRow("Venta de ejemplo A", "Cliente demo 1", "$ 1,200"),
            DemoRow("Venta de ejemplo B", "Cliente demo 2", "$ 860"),
            DemoRow("Venta de ejemplo C", "Cliente demo 3", "$ 450")
        )
    ),
    Section(
        "gastos", "Gastos", "Egresos del negocio",
        listOf(
            DemoRow("Gasto de ejemplo: servicios", "Mensual", "$ 320"),
            DemoRow("Gasto de ejemplo: publicidad", "Mensual", "$ 500"),
            DemoRow("Gasto de ejemplo: materiales", "Semanal", "$ 210")
        )
    ),
    Section(
        "ganancias", "Ganancias", "Ventas menos gastos",
        listOf(
            DemoRow("Ventas (demo)", "Periodo de ejemplo", "$ 12,450"),
            DemoRow("Gastos (demo)", "Periodo de ejemplo", "$ 7,320"),
            DemoRow("Ganancia (demo)", "Ventas - Gastos", "$ 5,130")
        )
    ),
    Section(
        "pedidos", "Pedidos", "Seguimiento de pedidos",
        listOf(
            DemoRow("Pedido demo #001", "Pendiente", "$ 300"),
            DemoRow("Pedido demo #002", "En proceso", "$ 150"),
            DemoRow("Pedido demo #003", "Entregado", "$ 90")
        )
    ),
    Section(
        "inventario", "Inventario", "Existencias",
        listOf(
            DemoRow("Producto demo A", "Stock de ejemplo", "25 uds"),
            DemoRow("Producto demo B", "Stock de ejemplo", "4 uds"),
            DemoRow("Producto demo C", "Stock de ejemplo", "0 uds")
        )
    ),
    Section(
        "clientes", "Clientes", "Cartera de clientes",
        listOf(
            DemoRow("Cliente demo 1", "Registro de ejemplo", "Activo"),
            DemoRow("Cliente demo 2", "Registro de ejemplo", "Activo"),
            DemoRow("Cliente demo 3", "Registro de ejemplo", "Inactivo")
        )
    ),
    Section(
        "empleados", "Empleados", "Equipo de trabajo",
        listOf(
            DemoRow("Empleado demo 1", "Rol de ejemplo", "Activo"),
            DemoRow("Empleado demo 2", "Rol de ejemplo", "Activo")
        )
    ),
    Section(
        "agentes", "Agentes de IA", "Agentes especializados",
        listOf(
            DemoRow("Agente administrador", "Sin conexion a un modelo de IA", "No conectado"),
            DemoRow("Agente de ventas", "Sin conexion a un modelo de IA", "No conectado"),
            DemoRow("Agente financiero", "Sin conexion a un modelo de IA", "No conectado"),
            DemoRow("Agente de marketing", "Sin conexion a un modelo de IA", "No conectado")
        )
    ),
    Section(
        "automatizaciones", "Automatizaciones", "Flujos automaticos",
        listOf(
            DemoRow("Recordatorio de cobro", "Plantilla de ejemplo", "No activa"),
            DemoRow("Aviso de stock bajo", "Plantilla de ejemplo", "No activa")
        )
    ),
    Section(
        "alertas", "Notificaciones y alertas", "Avisos importantes",
        listOf(
            DemoRow("Alerta demo: stock bajo", "Ejemplo", "Aviso"),
            DemoRow("Alerta demo: pedido pendiente", "Ejemplo", "Aviso")
        )
    ),
    Section(
        "actividad", "Actividad reciente", "Ultimos movimientos",
        listOf(
            DemoRow("Actividad demo: venta registrada", "Ejemplo", "Hoy"),
            DemoRow("Actividad demo: cliente agregado", "Ejemplo", "Ayer")
        )
    ),
    Section(
        "configuracion", "Configuracion", "Ajustes de la plataforma",
        listOf(
            DemoRow("Version de la app", "THOR TECHNOLOGIC LABS", "1.0"),
            DemoRow("Servidor / backend", "Aun no existe", "No conectado"),
            DemoRow("Cuenta y empresa", "Aun no existe", "Pendiente")
        )
    )
)

// ---------- Navegacion ----------

private const val ROUTE_WELCOME = "welcome"
private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_SECTION = "section/{id}"

@Composable
fun ThorTechnologyApp() {
    MaterialTheme {
        val navController = rememberNavController()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ThorBackground)
                .systemBarsPadding()
        ) {
            NavHost(navController = navController, startDestination = ROUTE_WELCOME) {
                composable(ROUTE_WELCOME) {
                    WelcomeScreen(onStart = { navController.navigate(ROUTE_DASHBOARD) })
                }
                composable(ROUTE_DASHBOARD) {
                    DashboardScreen(navController)
                }
                composable(ROUTE_SECTION) { entry ->
                    val id = entry.arguments?.getString("id")
                    val section = sections.firstOrNull { it.id == id }
                    if (section != null) {
                        SectionScreen(section = section, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

// ---------- Pantallas ----------

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("THOR", color = ThorSilver, fontSize = 38.sp, fontWeight = FontWeight.Black)
        Text("TECHNOLOGIC LABS", color = ThorBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "Inteligencia que transforma.",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Tu centro de control tecnológico", color = ThorSilver)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(containerColor = ThorBlue),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Iniciar plataforma")
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Versión 1.0 • Android", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun DemoBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ThorWarn.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(
            "DATOS DEMOSTRATIVOS: la informacion mostrada es de ejemplo. " +
                "Aun no hay backend ni integraciones conectadas.",
            color = ThorWarn,
            fontSize = 12.sp
        )
    }
}

@Composable
fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ThorCard),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = ThorMuted, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = ThorCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("demo", color = ThorWarn, fontSize = 10.sp)
        }
    }
}

@Composable
fun DashboardScreen(navController: NavHostController) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text("THOR", color = ThorSilver, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Text("Resumen empresarial", color = ThorBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            DemoBanner()
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiCard("Ventas", "$ 12,450", Modifier.weight(1f))
                KpiCard("Gastos", "$ 7,320", Modifier.weight(1f))
                KpiCard("Ganancias", "$ 5,130", Modifier.weight(1f))
            }
        }
        item {
            Text(
                "Modulos",
                color = ThorSilver,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(sections) { section ->
            SectionCard(section = section, onClick = {
                navController.navigate("section/${section.id}")
            })
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun SectionCard(section: Section, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = ThorCard),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(ThorBlue.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    section.title.take(1),
                    color = ThorCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(section.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(section.subtitle, color = ThorMuted, fontSize = 12.sp)
            }
            Text(">", color = ThorMuted, fontSize = 18.sp)
        }
    }
}

@Composable
fun SectionScreen(section: Section, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("< Volver al panel", color = ThorCyan)
        }
        Text(section.title, color = ThorSilver, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(section.subtitle, color = ThorMuted, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(10.dp))
        DemoBanner()
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(section.rows) { row ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ThorCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(row.detail, color = ThorMuted, fontSize = 12.sp)
                        }
                        Text(row.value, color = ThorCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
