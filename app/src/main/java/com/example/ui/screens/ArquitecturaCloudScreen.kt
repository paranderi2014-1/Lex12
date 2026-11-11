package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ArquitecturaCloudScreen(
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Topología", "Microservicios", "DevOps & K8s", "Observabilidad", "Roadmap")

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("tab_arch_$index"),
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> item { TopologyTabContent() }
                1 -> item { MicroservicesTabContent() }
                2 -> item { DevOpsTabContent() }
                3 -> item { ObservabilityTabContent() }
                4 -> item { RoadmapTabContent() }
            }
        }
    }
}

@Composable
private fun TopologyTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.CloudQueue, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Topología Multi-Región con Edge Cache", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Cloudflare Edge (WAF + L7 Cache) -> Multi-Region ALB -> EKS / GKE Clusters", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        ArchSectionCard(
            title = "1. Borde y Caché Perimetral (Edge Caching)",
            icon = Icons.Default.Speed,
            items = listOf(
                "Cloudflare Enterprise / Fastly con POPs en Asunción, São Paulo y Buenos Aires.",
                "Caché de consultas de jurisprudencia y calculadoras legales estáticas con TTL de 24h.",
                "Latencia perimetral garantizada < 30ms para consultas frecuentes."
            )
        )

        ArchSectionCard(
            title = "2. Balanceadores de Carga Multi-Región",
            icon = Icons.Default.Dns,
            items = listOf(
                "AWS Global Accelerator o GCP HTTPS Load Balancer con conmutación por error (Failover < 5s).",
                "Región Principal: us-east-1 (N. Virginia) con réplica de recuperación de desastres (DR) en sa-east-1 (São Paulo).",
                "Certificados SSL/TLS 1.3 gestionados con HSTS y HTTP/3 habilitado."
            )
        )

        ArchSectionCard(
            title = "3. Base de Datos Distribuida (Data Tier)",
            icon = Icons.Default.Security,
            items = listOf(
                "PostgreSQL Multi-Az con extensión pgvector para embeddings de Acuerdos y Sentencias de la CSJ.",
                "Aislamiento estricto multi-tenant con Row Level Security (RLS) basado en workspace_id.",
                "Capa de caché de sesiones y rate-limiting en clúster Redis distribuido (Redis Cluster v7)."
            )
        )
    }
}

@Composable
private fun MicroservicesTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MicroserviceCard(
            name = "ms-api-gateway",
            tech = "Node.js 22 LTS / Express / Envoy",
            description = "Validación de JWT (RS256 con claves rotativas), control de acceso basado en roles (RBAC), limitador de tasa Token Bucket y enrutamiento a microservicios."
        )

        MicroserviceCard(
            name = "ms-honorarios-calculos",
            tech = "Node.js / TypeScript / BigNumber.js",
            description = "Motor de reglas parametrizadas para Ley 1376/88 (cuantías, jornales, instancias) y Ley 213/93 (preaviso, indemnización, aguinaldo). 100% auditable sin redondeo flotante."
        )

        MicroserviceCard(
            name = "ms-jurisprudencia-search",
            tech = "Node.js + pgvector + PostgreSQL GIN",
            description = "Búsqueda híbrida que combina texto exacto (Postgres Full-Text) y similitud semántica vectorial con Reciprocal Rank Fusion (RRF)."
        )

        MicroserviceCard(
            name = "ms-vigilancia-worker",
            tech = "Node.js Worker + BullMQ + Redis",
            description = "Conexión a la API del Poder Judicial CSJ con rate limit (12 req/min), barrido a las 7:01, 9:30 y 13:01 hs, descarga de providencias y alertas por WhatsApp/Email."
        )

        MicroserviceCard(
            name = "ms-contratos-docgen",
            tech = "Node.js + docx-templates + Puppeteer",
            description = "Motor de renderizado y validación de 92 cláusulas normativas. Generación de entregables DOCX y PDF de alta fidelidad tipográfica."
        )
    }
}

@Composable
private fun DevOpsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Infraestructura como Código (Terraform)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Módulos Terraform declarativos para VPCs, Subnets privadas, Clústeres EKS, Security Groups, RDS Multi-AZ y buckets S3 cifrados con KMS.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "terraform/modules/\n├── vpc_multiregion/\n├── eks_cluster_nodegroups/\n├── rds_postgres_pgvector/\n└── kms_vault_secrets/",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Despliegue en Kubernetes (K8s)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("• Horizontal Pod Autoscalers (HPA) con métricas de CPU y cola BullMQ.\n• NetworkPolicies de zero-trust entre microservicios.\n• Despliegues progresivos Canary con ArgoCD y Flagger.\n• Secrets montados desde AWS Secrets Manager vía External Secrets Operator.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Pipeline CI/CD y Pruebas Unitarias", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("• Pruebas unitarias con Jest en Node.js (mínimo 85% cobertura en fórmulas de Ley 1376 y Ley 213).\n• Escaneo de vulnerabilidades con Trivy y Snyk.\n• Construcción de imágenes Docker Distroless con firmas Cosign.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun ObservabilityTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ArchSectionCard(
            title = "Métricas y Monitoreo (Prometheus + Grafana)",
            icon = Icons.Default.Timeline,
            items = listOf(
                "Exportadores Prometheus en cada pod de Node.js (tasa de requests, latencia P95/P99, error rate 5xx).",
                "Dashboards en Grafana con visualización de estado de la API de la CSJ y tiempos de respuesta de base de datos.",
                "Alertas configuradas vía Alertmanager a Slack y PagerDuty si la tasa de error 5xx supera el 1% en una ventana de 5 minutos."
            )
        )

        ArchSectionCard(
            title = "Logs Centralizados y Trazas (Loki + OpenTelemetry)",
            icon = Icons.Default.Code,
            items = listOf(
                "Trazabilidad distribuida con TraceID y SpanID compartidos a través de los microservicios.",
                "Logs estructurados en formato JSON (Pino / Winston) indexados por Grafana Loki.",
                "Anonimización estricta de contraseñas de la CSJ y datos PII en las trazas de log para cumplimiento de la Ley 7593/25."
            )
        )
    }
}

@Composable
private fun RoadmapTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RoadmapItem("Fase 0: Cimientos e Infraestructura (2 semanas)", "Terraform IaC, clúster EKS multi-región, Auth JWT, base PostgreSQL y App Shell unificado.")
        RoadmapItem("Fase 1: Honorarios y Jurisprudencia (6 semanas)", "Microservicio de aranceles (Ley 1376/88), liquidación (Ley 213/93) y buscador semántico de 3.000+ Acuerdos y Sentencias.")
        RoadmapItem("Fase 2: Vigilancia Judicial y Contratos (6 semanas)", "Worker de conexión periódica CSJ con KMS, alertas WhatsApp, wizard de 92 cláusulas contractuales.")
        RoadmapItem("Fase 3: Ejecutivos y Compliance MTESS (4 semanas)", "Motor de plazos procesales CPC, cálculo de intereses y baremos de multas según Dec. 1989/24.")
        RoadmapItem("Fase 4: Gestión CRM, Escritos y Privacidad (8 semanas)", "Fichas de clientes, time-tracking activo, E-Discovery documental, anonimizador local y análisis predictivo.")
        RoadmapItem("Total Estimado: 26 semanas", "Ecosistema empresarial legal completo con alta disponibilidad, observabilidad y cumplimiento legal paraguayo.")
    }
}

@Composable
private fun ArchSectionCard(
    title: String,
    icon: ImageVector,
    items: List<String>
) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { line ->
                Text(text = "• $line", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

@Composable
private fun MicroserviceCard(
    name: String,
    tech: String,
    description: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, fontWeight = FontWeight.Black, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Surface(shape = RoundedCornerShape(4.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)) {
                    Text(tech, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RoadmapItem(
    phase: String,
    detail: String
) {
    Card(shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(phase, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            Text(detail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
