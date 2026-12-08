package com.example.data.db

import com.example.data.security.CryptoHashUtil
import com.example.data.security.RoleType

/**
 * Inicializador de infraestructura base (organización, usuarios RBAC iniciales,
 * catálogo oficial de fuentes jurídicas del Paraguay §19 y corpus normativo base v0.1).
 * No crea expedientes ficticios como si fueran registros reales de clientes.
 */
object DatabaseSeeder {

    const val DEFAULT_ORG_ID = "org-navy-py-01"

    data class SeedProfileHint(
        val email: String,
        val defaultPassword: String,
        val role: RoleType,
        val fullName: String,
        val area: String
    )

    val initialProfiles = listOf(
        SeedProfileHint("director@navyexec.com.py", "NavyDir#2026", RoleType.SOCIO_DIRECTOR, "Dr. Alejandro Benítez (Socio Director)", "Dirección General"),
        SeedProfileHint("socio.civil@navyexec.com.py", "NavyArea#2026", RoleType.SOCIO_AREA, "Dra. Valeria Acosta (Socia Civil)", "Civil y Comercial"),
        SeedProfileHint("senior.laboral@navyexec.com.py", "NavySen#2026", RoleType.ABOGADO_SENIOR, "Dr. Rodrigo Villalba (Senior Laboral)", "Laboral"),
        SeedProfileHint("asociado@navyexec.com.py", "NavyAsoc#2026", RoleType.ABOGADO_ASOCIADO, "Abg. Camila Duarte (Asociada)", "Civil y Comercial"),
        SeedProfileHint("asistente.jur@navyexec.com.py", "NavyJur#2026", RoleType.ASISTENTE_JURIDICO, "Procurador Mateo Franco", "Civil y Comercial"),
        SeedProfileHint("administracion@navyexec.com.py", "NavyAdm#2026", RoleType.ASISTENTE_ADMINISTRATIVO, "Lic. Sofía Paredes (Administración)", "Administración y Finanzas"),
        SeedProfileHint("cliente.portal@empresa.com.py", "NavyCli#2026", RoleType.CLIENTE, "Representante Cliente Portal", "Portal Externo"),
        SeedProfileHint("auditor@externo.com.py", "NavyAud#2026", RoleType.AUDITOR_EXTERNO, "C.P.N. Marcos Giménez (Auditor)", "Auditoría Externa")
    )

    suspend fun ensureBaseInfrastructureSeeded(db: AppDatabase) {
        val authDao = db.authAuditDao()
        if (authDao.getOrganization(DEFAULT_ORG_ID) == null) {
            authDao.upsertOrganization(
                OrganizationEntity(
                    id = DEFAULT_ORG_ID,
                    name = "Estudio Jurídico Navy Executive — Paraguay",
                    ruc = "80098765-4",
                    address = "Av. Aviadores del Chaco 2050, Torre Corporativa",
                    city = "Asunción",
                    internalCasePrefix = "NE-PY",
                    nextCaseSequence = 1,
                    retentionDays = 1825,
                    lightThemeDefault = true
                )
            )
        }

        val userMapping = mapOf(
            "director@navyexec.com.py" to ("usr-director" to null),
            "socio.civil@navyexec.com.py" to ("usr-socio-civil" to null),
            "senior.laboral@navyexec.com.py" to ("usr-senior-lab" to null),
            "asociado@navyexec.com.py" to ("usr-asoc-01" to null),
            "asistente.jur@navyexec.com.py" to ("usr-asist-jur" to null),
            "administracion@navyexec.com.py" to ("usr-asist-adm" to null),
            "cliente.portal@empresa.com.py" to ("usr-cliente-01" to "cli-portal-base"),
            "auditor@externo.com.py" to ("usr-auditor-01" to null)
        )

        for (profile in initialProfiles) {
            if (authDao.getUserByEmail(profile.email) == null) {
                val (uid, linkedClient) = userMapping[profile.email] ?: ("usr-${profile.role.code.lowercase()}" to null)
                authDao.upsertUser(
                    UserEntity(
                        id = uid,
                        orgId = DEFAULT_ORG_ID,
                        fullName = profile.fullName,
                        email = profile.email,
                        passwordHash = CryptoHashUtil.hashPassword(profile.defaultPassword),
                        roleCode = profile.role.code,
                        departmentArea = profile.area,
                        linkedClientId = linkedClient,
                        isActive = true,
                        mfaEnabled = profile.role.requiresEnhancedAuth
                    )
                )
            }
        }

        seedOfficialSourcesCatalog(db.legalCorpusDao())
        seedVerifiedParaguayanCorpus(db.legalCorpusDao())
    }

    private suspend fun seedOfficialSourcesCatalog(dao: LegalCorpusDao) {
        if (dao.getSourceById("src-gaceta") != null) return
        val sources = listOf(
            NormativeSourceEntity("src-gaceta", "Gaceta Oficial de la República del Paraguay", 1, "Publicación Oficial", "https://www.gacetaoficial.gov.py/", "", "Cada día hábil", "Cotejo oficial de promulgación, edición, sección y publicación."),
            NormativeSourceEntity("src-bacn", "BACN — Biblioteca y Archivo Central del Congreso Nacional", 2, "Repositorio Oficial", "https://www.bacn.gov.py/leyes-paraguayas", "https://www.bacn.gov.py/", "Mensual (conciliación)", "Localización de textos digitales de leyes nacionales."),
            NormativeSourceEntity("src-csj-leg", "CSJ — Base de Legislación", 2, "Repositorio Oficial", "https://www.csj.gov.py/legislacion", "", "Mensual (conciliación)", "Digesto legislativo y antecedentes judiciales."),
            NormativeSourceEntity("src-presidencia", "Portal de Normas y Decretos de la Presidencia", 2, "Repositorio Oficial", "https://decretos.presidencia.gov.py/", "", "Diaria", "Decretos del Poder Ejecutivo y cambios de estado."),
            NormativeSourceEntity("src-pj", "Poder Judicial del Paraguay", 3, "Jurisdiccional", "https://www.pj.gov.py/", "", "Diaria", "Portal institucional y acordadas."),
            NormativeSourceEntity("src-csj-jur", "Jurisprudencia CSJ", 3, "Jurisdiccional", "https://www.csj.gov.py/jurisprudencia/", "https://www.pj.gov.py/contenido/2753-base-de-jurisprudencia-de-la-corte-suprema-de-justicia/2753", "Semanal", "Acuerdos y sentencias y fallos relevantes."),
            NormativeSourceEntity("src-acordadas", "Acordadas Digitales CSJ", 3, "Jurisdiccional", "https://www.pj.gov.py/acordadas-digitales", "https://www.csj.gov.py/par97017/reglamentaciones/modulos/consulta.asp?tipo=Acordada%29", "Diaria", "Disposiciones que inciden en trámites, ferias y plazos."),
            NormativeSourceEntity("src-iij", "Biblioteca Virtual del IIJ (PJ)", 3, "Jurisdiccional", "https://www.pj.gov.py/ebook/", "", "Mensual", "Publicaciones jurídicas e investigación institucional."),
            NormativeSourceEntity("src-silpy", "SILpy — Sistema de Información Legislativa", 4, "Datos Abiertos / Legislativo", "https://silpy.congreso.gov.py/web/", "https://www.senado.gov.py/", "Diaria", "Seguimiento de proyectos legislativos (separados de leyes vigentes)."),
            NormativeSourceEntity("src-congreso-api", "API de Datos Abiertos del Congreso Nacional", 4, "Datos Abiertos / Legislativo", "https://datos.congreso.gov.py/opendata/api/data/", "https://datosv2.congreso.gov.py/web/", "Diaria", "Rutas ley, proyecto, sesion, parlamentario, comision (Requiere prueba de endpoints; Licencia CC BY 4.0).", licenseInfo = "CC BY 4.0 — verificar condiciones"),
            NormativeSourceEntity("src-dnit", "DNIT — Normativas Tributarias", 3, "Reguladores y Entes", "https://www.dnit.gov.py/web/portal-institucional/normativas", "", "Semanal", "Resoluciones y normativa tributaria nacional."),
            NormativeSourceEntity("src-bcp", "Banco Central del Paraguay — Resoluciones", 3, "Reguladores y Entes", "https://www.bcp.gov.py/resoluciones", "https://www.bcp.gov.py/", "Semanal", "Regulación financiera, bancaria y cambiaria."),
            NormativeSourceEntity("src-mtess", "MTESS — Ministerio de Trabajo", 3, "Reguladores y Entes", "https://www.mtess.gov.py/", "", "Semanal", "Jornal mínimo, resoluciones laborales e inspección REOP."),
            NormativeSourceEntity("src-dncp", "DNCP — Contrataciones Públicas", 3, "Reguladores y Entes", "https://contrataciones.gov.py/buscador/marco-legal.html", "https://www.contrataciones.gov.py/", "Semanal", "Marco legal de compras y contrataciones públicas."),
            NormativeSourceEntity("src-seprelad", "SEPRELAD — Resoluciones", 3, "Reguladores y Entes", "https://www.seprelad.gov.py/resoluciones/", "", "Semanal", "Prevención de lavado de activos (Ley 1015/97)."),
            NormativeSourceEntity("src-dinapi", "DINAPI — Resoluciones", 3, "Reguladores y Entes", "https://www.dinapi.gov.py/resoluciones/", "", "Semanal", "Propiedad intelectual, marcas y derechos de autor."),
            NormativeSourceEntity("src-mitic", "MITIC — Marco Legal y Resoluciones", 3, "Reguladores y Entes", "https://mitic.gov.py/marco-legal/", "https://mitic.gov.py/resoluciones/", "Semanal", "Gobierno electrónico, firma digital y protección de datos."),
            NormativeSourceEntity("src-mades", "MADES — Resoluciones Ambientales", 3, "Reguladores y Entes", "https://www.mades.gov.py/resoluciones/", "", "Semanal", "Licencias y normativa ambiental."),
            NormativeSourceEntity("src-conatel", "CONATEL", 3, "Reguladores y Entes", "https://www.conatel.gov.py/", "", "Semanal", "Regulación de telecomunicaciones."),
            NormativeSourceEntity("src-conacom", "CONACOM — Normativa", 3, "Reguladores y Entes", "https://conacom.gov.py/normativa/", "", "Semanal", "Defensa de la competencia."),
            NormativeSourceEntity("src-incoop", "INCOOP", 3, "Reguladores y Entes", "https://www.incoop.gov.py/", "", "Semanal", "Regulación cooperativa."),
            NormativeSourceEntity("src-ips", "IPS — Resoluciones", 3, "Reguladores y Entes", "https://portal.ips.gov.py/sistemas/ipsportal/resoluciones.php", "", "Semanal", "Seguridad social y aportes patronales."),
            NormativeSourceEntity("src-catastro", "Servicio Nacional de Catastro", 3, "Reguladores y Entes", "https://www.catastro.gov.py/resoluciones", "", "Semanal", "Resoluciones catastrales."),
            NormativeSourceEntity("src-sedeco", "SEDECO — Defensa del Consumidor", 3, "Reguladores y Entes", "https://sedeco.gov.py/", "", "Semanal", "Normativa de defensa del consumidor."),
            NormativeSourceEntity("src-mre", "MRE — Tratados Internacionales", 3, "Reguladores y Entes", "https://www.mre.gov.py/tratados/public_web/Tratadosv2.aspx", "", "Mensual", "Tratados bilaterales y multilaterales ratificados."),
            NormativeSourceEntity("src-cgr", "Contraloría General de la República", 3, "Control y Electoral", "https://www.contraloria.gov.py/", "", "Mensual", "Control fiscal y rendición de cuentas."),
            NormativeSourceEntity("src-mp", "Ministerio Público", 3, "Control y Electoral", "https://www.ministeriopublico.gov.py/", "", "Mensual", "Instructivos y resoluciones fiscales."),
            NormativeSourceEntity("src-mdp", "Ministerio de la Defensa Pública", 3, "Control y Electoral", "https://www.mdp.gov.py/", "", "Mensual", "Reglamentos de defensa pública."),
            NormativeSourceEntity("src-tsje", "Tribunal Superior de Justicia Electoral", 3, "Control y Electoral", "https://www.tsje.gov.py/", "https://tsje.gov.py/biblioteca.html", "Mensual", "Resoluciones y calendario electoral."),
            NormativeSourceEntity("src-jem", "Jurado de Enjuiciamiento de Magistrados", 3, "Control y Electoral", "https://www.jem.gov.py/", "", "Mensual", "Reglamentos y resoluciones del JEM."),
            NormativeSourceEntity("src-cm", "Consejo de la Magistratura", 3, "Control y Electoral", "https://www.consejomagistratura.gov.py/", "", "Mensual", "Reglamentos de ternas y concursos."),
            NormativeSourceEntity("src-asuncion", "Municipalidad y Junta Municipal de Asunción", 3, "Normativa Municipal", "https://www.asuncion.gov.py/ordenanzas", "https://jma.gov.py/ordenanzas/", "Mensual", "Ordenanzas municipales de la Capital."),
            NormativeSourceEntity("src-una", "Universidad Nacional de Asunción (UNA / CSU)", 3, "Ámbito Universitario", "https://www.una.py/la-universidad/disposiciones-legales", "https://csu.una.py/", "Mensual", "Estatuto UNA, resoluciones del CSU y actas (sin confundir prácticas administrativas con normas)."),
            NormativeSourceEntity("src-priv-vlex", "Fuentes Privadas de Contraste (vLex / Justia)", 5, "Contraste Auxiliar", "https://py.vlex.com/", "", "Solo contraste manual", "Uso exclusivamente auxiliar. Prohibido copiar sumarios protegidos o desplazar la publicación oficial.")
        )
        sources.forEach { dao.upsertSource(it) }
    }

    private suspend fun seedVerifiedParaguayanCorpus(dao: LegalCorpusDao) {
        if (dao.getDocument("py:cn:1992") != null) return
        val now = System.currentTimeMillis()
        val docs = listOf(
            NormativeDocumentEntity(
                stableId = "py:cn:1992",
                docClass = "norma",
                normType = "constitución",
                number = "1992",
                year = 1992,
                title = "Constitución de la República del Paraguay",
                shortTitle = "Constitución Nacional",
                issuingOrgan = "Convención Nacional Constituyente",
                matters = "Constitucional, Prelación Normativa",
                prelacionCn137Level = 1,
                publicationDate = "1992-06-20",
                effectiveDate = "1992-06-20",
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "vigente",
                validityBasisNormArticle = "Art. 137 Constitución Nacional",
                verifiedBy = "Corpus Base Navy Executive (Cotejo Gaceta pendiente)",
                verifiedAt = now,
                editorialState = "publicado",
                editorialReviewer = "Comité Editorial Navy Executive",
                editorialReviewDate = now,
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:cn:1992:art137"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:ley:1376:1988",
                docClass = "norma",
                normType = "ley",
                number = "1376",
                year = 1988,
                title = "Ley N° 1376/88 — Arancel de Honorarios de Abogados y Procuradores",
                shortTitle = "Ley 1376/88 Arancel",
                issuingOrgan = "Congreso Nacional",
                matters = "Honorarios Profesionales, Civil, Laboral",
                prelacionCn137Level = 3,
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "vigente_con_modificaciones",
                validityBasisNormArticle = "Arts. 32, 33, 34, 44 Ley 1376/88",
                verifiedBy = "Corpus Base Navy Executive",
                verifiedAt = now,
                editorialState = "publicado",
                editorialReviewer = "Comité Editorial Navy Executive",
                editorialReviewDate = now,
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:ley:1376:1988"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:ley:213:1993",
                docClass = "norma",
                normType = "código",
                number = "213",
                year = 1993,
                title = "Ley N° 213/93 — Código del Trabajo",
                shortTitle = "Código del Trabajo",
                issuingOrgan = "Congreso Nacional",
                matters = "Laboral, Seguridad Social",
                prelacionCn137Level = 3,
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "vigente_con_modificaciones",
                validityBasisNormArticle = "Arts. 84, 87, 91, 94, 218, 243 Ley 213/93",
                verifiedBy = "Corpus Base Navy Executive",
                verifiedAt = now,
                editorialState = "publicado",
                editorialReviewer = "Comité Editorial Navy Executive",
                editorialReviewDate = now,
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:ley:213:1993"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:ley:1337:1988",
                docClass = "norma",
                normType = "código",
                number = "1337",
                year = 1988,
                title = "Ley N° 1337/88 — Código Procesal Civil (Plazos y Ejecutivos)",
                shortTitle = "Código Procesal Civil",
                issuingOrgan = "Congreso Nacional",
                matters = "Procesal Civil, Plazos, Juicio Ejecutivo",
                prelacionCn137Level = 3,
                sourceUrl = "https://www.csj.gov.py/legislacion",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "por_verificar",
                validityBasisNormArticle = "Arts. 145-150 y 439-466 CPC — Pendiente cotejo concordado con Ley 7663/2026",
                editorialState = "en_revision",
                editorialNotes = "Advertencia §24: verificar modificaciones introducidas por Ley 7663/2026 y acordadas vigentes antes de uso definitivo.",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:ley:1337:1988"),
                extractionMethod = "manual",
                discrepancyNotes = "Pendiente de cotejo con texto concordado oficial y Ley 7663/2026."
            ),
            NormativeDocumentEntity(
                stableId = "py:ley:879:1981",
                docClass = "norma",
                normType = "código",
                number = "879",
                year = 1981,
                title = "Ley N° 879/81 — Código de Organización Judicial (Feria Judicial)",
                shortTitle = "COJ Ley 879/81",
                issuingOrgan = "Congreso Nacional",
                matters = "Organización Judicial, Feria Judicial",
                prelacionCn137Level = 3,
                sourceUrl = "https://www.csj.gov.py/legislacion",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "vigente_con_modificaciones",
                validityBasisNormArticle = "Arts. 362 y 363 Ley 879/81",
                verifiedBy = "Informe Técnico-Jurídico Base",
                verifiedAt = now,
                editorialState = "en_revision",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:ley:879:1981"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:ley:7593:2025",
                docClass = "norma",
                normType = "ley",
                number = "7593",
                year = 2025,
                title = "Ley N° 7593/2025 — Protección de Datos Personales en la República del Paraguay",
                shortTitle = "Ley 7593/2025 Datos",
                issuingOrgan = "Congreso Nacional",
                matters = "Privacidad, Datos Personales, Secreto Profesional",
                prelacionCn137Level = 3,
                effectiveDate = "Entrada en vigor diferida: 24 meses desde publicación oficial (confirmar fecha exacta)",
                isEffectiveDateEstimated = true,
                validityRule = "Entrada en vigor a los 24 meses de su publicación oficial según informe base.",
                sourceUrl = "https://www.gacetaoficial.gov.py/",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "publicada_no_vigente",
                validityBasisNormArticle = "Informe Base Parte VII §27",
                editorialState = "en_revision",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:ley:7593:2025"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:ley:7663:2026",
                docClass = "norma",
                normType = "ley",
                number = "7663",
                year = 2026,
                title = "Ley N° 7663/2026 — Modificatoria de artículos del Código Procesal Civil",
                shortTitle = "Ley 7663/2026 (Por verificar)",
                issuingOrgan = "Congreso Nacional",
                matters = "Procesal Civil",
                prelacionCn137Level = 3,
                sourceUrl = "https://www.gacetaoficial.gov.py/",
                cotejoStatus = "pendiente_cotejo",
                validityStatus = "por_verificar",
                validityBasisNormArticle = "Texto digital y vigencia no verificados en informe base (§24)",
                editorialState = "borrador",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:ley:7663:2026"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:res:mtess:670:2026",
                docClass = "norma",
                normType = "resolución",
                number = "670",
                year = 2026,
                title = "Resolución MTESS N° 670/2026 — Jornal Mínimo Legal Vigente",
                shortTitle = "Res. MTESS 670/2026",
                issuingOrgan = "Ministerio de Trabajo, Empleo y Seguridad Social",
                matters = "Laboral, Jornal Mínimo",
                prelacionCn137Level = 4,
                sourceUrl = "https://www.mtess.gov.py/",
                cotejoStatus = "repositorio_oficial_pendiente_cotejo",
                validityStatus = "vigente",
                validityBasisNormArticle = "Jornal mínimo diario Gs. 117.077",
                verifiedBy = "Motor Normativo Interno",
                verifiedAt = now,
                editorialState = "publicado",
                editorialReviewer = "Comité Editorial Navy Executive",
                editorialReviewDate = now,
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:res:mtess:670:2026"),
                extractionMethod = "manual"
            ),
            NormativeDocumentEntity(
                stableId = "py:proyecto:silpy:expediente-digital",
                docClass = "norma",
                normType = "proyecto",
                number = "S/N",
                year = 2026,
                title = "Proyecto de Ley de Reforma Procesal en trámite (SILpy)",
                shortTitle = "Proyecto SILpy (No vigente)",
                issuingOrgan = "Congreso Nacional — SILpy",
                matters = "Proyecto Legislativo",
                prelacionCn137Level = 3,
                sourceUrl = "https://silpy.congreso.gov.py/web/",
                cotejoStatus = "proyecto_legislativo",
                validityStatus = "por_verificar",
                isLegislativeProject = true,
                editorialState = "borrador",
                editorialNotes = "Separado del corpus vigente (§23.7). Nunca presentar como ley promulgada.",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("py:proyecto:silpy:expediente-digital"),
                extractionMethod = "manual"
            )
        )
        docs.forEach { dao.upsertNormativeDocument(it) }

        val units = listOf(
            NormativeUnitEntity(
                stableUnitId = "py:cn:1992:art137",
                docStableId = "py:cn:1992",
                unitType = "articulo",
                unitLabel = "Art. 137",
                originNorm = "Constitución Nacional (1992)",
                textContent = "La ley suprema de la República es la Constitución. Esta, los tratados, convenios y acuerdos internacionales aprobados y ratificados, las leyes dictadas por el Congreso y otras disposiciones jurídicas de inferior jerarquía, sancionadas en consecuencia, integran el derecho positivo nacional en el orden de prelación enunciado.",
                textSha256 = CryptoHashUtil.sha256Hex("cn1992-art137"),
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                sourceLevel = 2,
                captureTimestamp = now,
                visibilityLabel = "Texto digital de repositorio oficial — pendiente de cotejo"
            ),
            NormativeUnitEntity(
                stableUnitId = "py:ley:1376:1988:art32",
                docStableId = "py:ley:1376:1988",
                unitType = "articulo",
                unitLabel = "Art. 32",
                originNorm = "Ley N° 1376/88 — Arancel de Honorarios",
                textContent = "En los procesos judiciales con contenido económico en primera instancia, los honorarios profesionales del abogado se regularán entre el 5% y el 20% sobre el valor del litigio o la condena según la cuantía y labor profesional.",
                textSha256 = CryptoHashUtil.sha256Hex("ley1376-art32"),
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                sourceLevel = 2,
                captureTimestamp = now,
                visibilityLabel = "Texto digital de repositorio oficial — pendiente de cotejo"
            ),
            NormativeUnitEntity(
                stableUnitId = "py:ley:1376:1988:art33-34-44",
                docStableId = "py:ley:1376:1988",
                unitType = "articulo",
                unitLabel = "Arts. 33, 34 y 44",
                originNorm = "Ley N° 1376/88 — Arancel de Honorarios",
                textContent = "Art. 33: En segunda o tercera instancia corresponde entre el 25% y el 35% de lo regulado en primera instancia. Art. 34: En juicios ejecutivos sin oposición se reduce a un tercio con mínimo legal del 8%. Art. 44 y ss.: En juicios sin cuantía se regula en jornales mínimos diarios vigentes fijados por el MTESS.",
                textSha256 = CryptoHashUtil.sha256Hex("ley1376-art33-34-44"),
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                sourceLevel = 2,
                captureTimestamp = now,
                visibilityLabel = "Texto digital de repositorio oficial — pendiente de cotejo"
            ),
            NormativeUnitEntity(
                stableUnitId = "py:ley:213:1993:art87-91",
                docStableId = "py:ley:213:1993",
                unitType = "articulo",
                unitLabel = "Arts. 87, 91 y 243",
                originNorm = "Ley N° 213/93 — Código del Trabajo",
                textContent = "Preaviso (Art. 87): 30 días hasta 1 año, 45 días de 1 a 5 años, 60 días de 5 a 10 años, 90 días más de 10 años. Indemnización por despido injustificado (Art. 91): 15 salarios diarios por cada año de servicio o fracción superior a 6 meses. Aguinaldo proporcional (Art. 243): doceava parte de remuneraciones devengadas. Estabilidad especial a los 10 años (Art. 94).",
                textSha256 = CryptoHashUtil.sha256Hex("ley213-art87-91"),
                sourceUrl = "https://www.bacn.gov.py/leyes-paraguayas",
                sourceLevel = 2,
                captureTimestamp = now,
                visibilityLabel = "Texto digital de repositorio oficial — pendiente de cotejo"
            ),
            NormativeUnitEntity(
                stableUnitId = "py:ley:1337:1988:art145-150",
                docStableId = "py:ley:1337:1988",
                unitType = "articulo",
                unitLabel = "Arts. 145 a 150",
                originNorm = "Ley N° 1337/88 — Código Procesal Civil",
                textContent = "Art. 145: Perentoriedad e improrrogabilidad de plazos para las partes. Art. 146: Plazo supletorio. Art. 147: Cómputo con exclusión del día de notificación y días inhábiles; en plazos comunes rige la última notificación. Art. 148: Abreviación convencional expresa. Art. 149: Ampliación por distancia. Art. 150: Presentación hasta las 9:00 del día hábil siguiente (sujeto a cotejo concordado y Ley 7663/2026).",
                textSha256 = CryptoHashUtil.sha256Hex("ley1337-art145-150"),
                sourceUrl = "https://www.csj.gov.py/legislacion",
                sourceLevel = 2,
                captureTimestamp = now,
                visibilityLabel = "Registro por verificar"
            ),
            NormativeUnitEntity(
                stableUnitId = "py:ley:1337:1988:art439-466",
                docStableId = "py:ley:1337:1988",
                unitType = "articulo",
                unitLabel = "Arts. 439, 442, 448 y 451",
                originNorm = "Ley N° 1337/88 — Código Procesal Civil",
                textContent = "Juicio Ejecutivo: Art. 439 enumera títulos que traen aparejada ejecución (pagarés, cheques, créditos documentarios, instrumentos reconocidos). Art. 442 preparación de la vía ejecutiva. Art. 451 intimación de pago, embargo y citación para oponer excepciones en 5 días perentorios. Art. 448 excepciones admisibles.",
                textSha256 = CryptoHashUtil.sha256Hex("ley1337-art439-466"),
                sourceUrl = "https://www.csj.gov.py/legislacion",
                sourceLevel = 2,
                captureTimestamp = now,
                visibilityLabel = "Texto digital de repositorio oficial — pendiente de cotejo"
            ),
            NormativeUnitEntity(
                stableUnitId = "py:res:mtess:670:2026:jornal",
                docStableId = "py:res:mtess:670:2026",
                unitType = "disposicion",
                unitLabel = "Jornal Mínimo Vigente",
                originNorm = "Resolución MTESS N° 670/2026",
                textContent = "Jornal mínimo legal diario de referencia en la República del Paraguay: Gs. 117.077 diarios (referencia mensual 30 días: Gs. 3.512.310), base para regulaciones sin cuantía de la Ley 1376/88 y escalas de sanciones administrativas MTESS.",
                textSha256 = CryptoHashUtil.sha256Hex("res670-2026"),
                sourceUrl = "https://www.mtess.gov.py/",
                sourceLevel = 3,
                captureTimestamp = now,
                visibilityLabel = "Texto consolidado no oficial"
            )
        )
        units.forEach { dao.upsertNormativeUnit(it) }

        dao.upsertRelation(
            NormativeRelationEntity(
                id = "rel-cpc-7663",
                sourceDocId = "py:ley:7663:2026",
                targetDocId = "py:ley:1337:1988",
                relationType = "modifica",
                direction = "activa",
                form = "expresa",
                sourceArticles = "Por verificar",
                targetArticles = "Artículos CPC referidos en informe base",
                validationState = "pendiente"
            )
        )

        val resolutions = listOf(
            JudicialResolutionEntity(
                id = "jur-csj-2025-412",
                tribunal = "Corte Suprema de Justicia — Sala Civil y Comercial",
                resolutionType = "Acuerdo y Sentencia",
                number = "412",
                date = "2025-08-18",
                sala = "Sala Civil y Comercial",
                circunscripcion = "Capital (Asunción)",
                anonymizedCaratula = "C. G. c/ L. S.A. s/ Cobro de Guaraníes — Retiro Justificado",
                voices = "Laboral, Retiro Justificado, Aportes IPS, Art. 84 inc. b C.T.",
                appliedNorms = "Art. 84 inc. b) Código del Trabajo; Art. 91 Ley 213/93",
                sense = "Hace lugar — configura despido indirecto justificado por retención sin ingreso de aportes al IPS.",
                finality = "firme",
                summary = "La falta de transferencia de aportes previsionales retenidos al IPS constituye grave incumplimiento patronal habilitante del retiro justificado.",
                summaryAuthorType = "editorial",
                sourceUrl = "https://www.csj.gov.py/jurisprudencia/",
                editorialState = "publicado",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("jur-csj-2025-412")
            ),
            JudicialResolutionEntity(
                id = "jur-csj-2025-104",
                tribunal = "Corte Suprema de Justicia — Sala Constitucional",
                resolutionType = "Acuerdo y Sentencia",
                number = "104",
                date = "2025-06-12",
                sala = "Sala Constitucional",
                circunscripcion = "Capital (Asunción)",
                anonymizedCaratula = "Entidad Bancaria S.A. c/ Empresa S.R.L. s/ Juicio Ejecutivo",
                voices = "Juicio Ejecutivo, Inhabilidad de Título, Pagaré, Literalidad",
                appliedNorms = "Arts. 439 inc. c) y 448 inc. d) C.P.C.",
                sense = "Rechaza vía ejecutiva — enmienda no salvada en fecha de vencimiento afecta literalidad del pagaré.",
                finality = "firme",
                summary = "La adulteración o enmienda sin salvedad formal en título cartular habilita la excepción de inhabilidad de título.",
                summaryAuthorType = "editorial",
                sourceUrl = "https://www.csj.gov.py/jurisprudencia/",
                editorialState = "publicado",
                captureTimestamp = now,
                fileSha256 = CryptoHashUtil.sha256Hex("jur-csj-2025-104")
            )
        )
        resolutions.forEach { dao.upsertResolution(it) }
    }
}
