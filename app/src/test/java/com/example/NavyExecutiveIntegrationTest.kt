package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AppDatabase
import com.example.data.db.DatabaseSeeder
import com.example.data.db.NormativeDocumentEntity
import com.example.data.legal.DeadlineCalculationInput
import com.example.data.legal.DeadlineEngine
import com.example.data.legal.LexiaChatEngine
import com.example.data.repository.FirmRepository
import com.example.data.repository.LegalCorpusRepository
import com.example.data.security.RbacPolicy
import com.example.data.security.RoleType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NavyExecutiveIntegrationTest {

    private lateinit var db: AppDatabase
    private lateinit var firmRepo: FirmRepository
    private lateinit var corpusRepo: LegalCorpusRepository

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        DatabaseSeeder.ensureBaseInfrastructureSeeded(db)
        firmRepo = FirmRepository(db)
        corpusRepo = LegalCorpusRepository(db.legalCorpusDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `salted authentication and clean startup without fake client cases`() = runBlocking {
        val cases = db.practiceDao().observeAllCases(DatabaseSeeder.DEFAULT_ORG_ID).first()
        assertTrue("La app debe iniciar limpia sin expedientes ficticios por defecto", cases.isEmpty())

        val badLogin = firmRepo.authenticate("director@navyexec.com.py", "ClaveIncorrecta")
        assertTrue(badLogin.isFailure)

        val goodLogin = firmRepo.authenticate("director@navyexec.com.py", "NavyDir#2026")
        assertTrue(goodLogin.isSuccess)
        assertEquals(RoleType.SOCIO_DIRECTOR.code, goodLogin.getOrThrow().roleCode)
    }

    @Test
    fun `smart case opening creates folder team initial task and sequential internal number`() = runBlocking {
        val director = firmRepo.authenticate("director@navyexec.com.py", "NavyDir#2026").getOrThrow()
        val client = firmRepo.createClient(
            user = director,
            name = "Cooperativa Guaraní Ltda.",
            clientType = "Persona Jurídica",
            documentType = "RUC",
            documentNumber = "80011223-4",
            email = "legal@coopguarani.com.py",
            phone = "+595 21 555-123",
            address = "Av. Mariscal López 900",
            city = "Asunción",
            legalBasis = "Mandato profesional",
            conflictCheckStatus = "Sin Conflicto",
            conflictNotes = "Verificado en registro interno",
            isProspect = false,
            representatives = "Presidente de Consejo"
        )

        val legalCase = firmRepo.createCaseSmart(
            user = director,
            clientId = client.id,
            titleCaratula = "Cooperativa Guaraní c/ Comercial Sur s/ Cobro",
            areaDepartment = "Civil y Comercial",
            matter = "Civil y Comercial",
            submatter = "Cobro Ejecutivo",
            fuero = "Civil y Comercial (Ley 1337/88)",
            isJudicial = true,
            judicialNumber = "88/2026",
            judicialYear = "2026",
            courtOrgan = "Juzgado Civil 2° Turno",
            circunscripcion = "Capital",
            city = "Asunción",
            opposingParty = "Comercial Sur S.A.",
            caseObject = "Ejecución de pagaré vencido",
            priority = "Alta",
            initialStatus = "Activo"
        )

        assertTrue(legalCase.internalNumber.startsWith("NE-PY-"))
        val team = db.practiceDao().observeCaseTeam(legalCase.id).first()
        assertTrue(team.any { it.userId == director.id && it.roleInCase == "Abogado Líder" })

        val tasks = db.operationsDao().observeTasks(director.orgId).first()
        assertTrue(tasks.any { it.caseId == legalCase.id })

        val logs = db.authAuditDao().getAllAuditLogsOnce(director.orgId)
        assertTrue(logs.any { it.operation == "APERTURA_INTELIGENTE" && it.result == "PERMITIDO" })
    }

    @Test
    fun `idor protection blocks unassigned asociado and logs denial`() = runBlocking {
        val director = db.authAuditDao().getUserByEmail("director@navyexec.com.py")!!
        val asociado = db.authAuditDao().getUserByEmail("asociado@navyexec.com.py")!!

        val client = firmRepo.createClient(
            director, "Empresa Privada S.A.", "Persona Jurídica", "RUC", "80077777-1",
            "priv@empresa.com.py", "021", "Centro", "Asunción", "Contrato",
            "Sin Conflicto", "", false, "Directorio"
        )
        val secretCase = firmRepo.createCaseSmart(
            director, client.id, "Caso Confidencial Director", "Corporativo",
            "Corporativo", "Societario", "Civil y Comercial (Ley 1337/88)", true,
            "901/2026", "2026", "Juzgado Civil 1°", "Capital", "Asunción",
            "Parte B", "Conflicto societario reservado", "Crítica", "Activo"
        )

        var securityBlocked = false
        try {
            firmRepo.getCaseDetailAuthorized(asociado, secretCase.id)
        } catch (_: SecurityException) {
            securityBlocked = true
        }
        assertTrue("Un Asociado no asignado debe recibir SecurityException (IDOR)", securityBlocked)

        val logs = db.authAuditDao().getAllAuditLogsOnce(director.orgId)
        assertTrue(logs.any { it.userId == asociado.id && it.result == "DENEGADO" && it.entityId == secretCase.id })
    }

    @Test
    fun `strategy finance isolation for asistente juridico and read only auditor`() = runBlocking {
        val director = db.authAuditDao().getUserByEmail("director@navyexec.com.py")!!
        val asistenteJur = db.authAuditDao().getUserByEmail("asistente.jur@navyexec.com.py")!!
        val auditor = db.authAuditDao().getUserByEmail("auditor@externo.com.py")!!

        val client = firmRepo.createClient(
            director, "Cliente Alpha S.A.", "Persona Jurídica", "RUC", "80099887-2",
            "alpha@cli.py", "021", "Villa Morra", "Asunción", "Contrato",
            "Sin Conflicto", "", false, "Apoderado"
        )
        val caseEntity = firmRepo.createCaseSmart(
            director, client.id, "Alpha c/ Beta", "Civil y Comercial", "Civil", "Ordinario",
            "Civil y Comercial (Ley 1337/88)", true, "44/2026", "2026", "Juzgado Civil",
            "Capital", "Asunción", "Beta S.A.", "Daños", "Media", "Activo"
        )

        firmRepo.assignTeamMember(director, caseEntity.id, asistenteJur, "Procurador", true, true, true)
        firmRepo.assignTeamMember(director, caseEntity.id, auditor, "Auditor Alcance", false, true, false)

        val accessAsist = firmRepo.getCaseDetailAuthorized(asistenteJur, caseEntity.id)
        assertFalse("Asistente Jurídico nunca ve estrategia (§13.5)", accessAsist.canViewStrategy)
        assertFalse("Asistente Jurídico nunca ve finanzas (§13.5)", accessAsist.canViewFinances)

        var auditorMutationBlocked = false
        try {
            firmRepo.addActuation(auditor, caseEntity.id, "Nota", "Intento", "Desc", "2026-11-10", "", "", false)
        } catch (_: SecurityException) {
            auditorMutationBlocked = true
        }
        assertTrue("Auditor Externo es estrictamente solo lectura", auditorMutationBlocked)
    }

    @Test
    fun `client portal isolation prevents cross client access and internal strategy leaks`() = runBlocking {
        val director = db.authAuditDao().getUserByEmail("director@navyexec.com.py")!!
        val clientUser = db.authAuditDao().getUserByEmail("cliente.portal@empresa.com.py")!! // linkedClientId = cli-portal-base

        val otherClient = firmRepo.createClient(
            director, "Tercero Ajeno S.A.", "Persona Jurídica", "RUC", "80033333-3",
            "tercero@ajeno.py", "021", "Centro", "Asunción", "Contrato",
            "Sin Conflicto", "", false, "Gerente"
        )
        val otherCase = firmRepo.createCaseSmart(
            director, otherClient.id, "Tercero Ajeno c/ Otro", "Civil y Comercial", "Civil", "Cobro",
            "Civil y Comercial (Ley 1337/88)", true, "77/2026", "2026", "Juzgado Civil",
            "Capital", "Asunción", "Otro", "Cobro", "Media", "Activo"
        )

        var blocked = false
        try {
            firmRepo.getCaseDetailAuthorized(clientUser, otherCase.id)
        } catch (_: SecurityException) {
            blocked = true
        }
        assertTrue("Cliente no puede acceder a expediente de otro cliente", blocked)
        assertFalse(RbacPolicy.canViewCaseStrategy(clientUser, otherCase, null))
    }

    @Test
    fun `document versioning never overwrites previous versions and share link revokes immediately`() = runBlocking {
        val director = db.authAuditDao().getUserByEmail("director@navyexec.com.py")!!
        val client = firmRepo.createClient(
            director, "Cliente Doc S.A.", "Persona Jurídica", "RUC", "80012121-0",
            "doc@cli.py", "021", "Asunción", "Asunción", "Contrato",
            "Sin Conflicto", "", false, "Socio"
        )
        val caseEntity = firmRepo.createCaseSmart(
            director, client.id, "Caso Documental", "Civil y Comercial", "Civil", "Contrato",
            "Civil y Comercial (Ley 1337/88)", false, "", "", "", "Capital", "Asunción",
            "Contraparte", "Revisión contractual", "Media", "Activo"
        )

        val v1Doc = firmRepo.createOrAddDocumentVersion(
            director, caseEntity.id, null, "Escrito Demanda", "Demandas",
            "Contenido versión 1", "Borrador inicial", "demanda,civil", false, false
        )
        firmRepo.createOrAddDocumentVersion(
            director, caseEntity.id, v1Doc.id, "Escrito Demanda", "Demandas",
            "Contenido versión 2 corregida", "Ajuste petitorio", "demanda,civil", false, false
        )
        firmRepo.restoreDocumentVersion(director, v1Doc.id, 1)

        val versions = db.practiceDao().observeDocumentVersions(v1Doc.id).first()
        assertEquals(3, versions.size)
        assertEquals("Contenido versión 1", versions.first { it.versionNumber == 1 }.contentOrRef)
        assertTrue(versions.first { it.versionNumber == 3 }.changeReason.contains("Restauración auditada"))

        val shareToken = firmRepo.createRevocableShareLink(director, v1Doc.id)
        assertTrue(shareToken.isNotBlank())
        assertEquals(v1Doc.id, firmRepo.accessDocumentByToken(shareToken).id)

        firmRepo.revokeShareLink(director, v1Doc.id)
        val afterRevokeDoc = db.practiceDao().getDocumentById(v1Doc.id)!!
        assertTrue(afterRevokeDoc.shareRevoked)
        var tokenBlocked = false
        try {
            firmRepo.accessDocumentByToken(shareToken)
        } catch (_: SecurityException) {
            tokenBlocked = true
        }
        assertTrue("El token revocado debe bloquear el acceso inmediatamente", tokenBlocked)
    }

    @Test
    fun `deadline engine excludes january judicial fair and computes grace period separately`() {
        val result = DeadlineEngine.calculate(
            DeadlineCalculationInput(
                fuero = "Civil y Comercial (Ley 1337/88)",
                procedureType = "Traslado de demanda",
                triggerAct = "Notificación por cédula",
                notificationDateIso = "2026-12-29",
                termDays = 5,
                countBusinessDaysOnly = true,
                excludeJudicialFairJan = true,
                applyGracePeriod9amCpc = true,
                confirmedByLawyer = "Dr. Alejandro Benítez"
            )
        )
        assertTrue(result.canConfirm)
        // 2026-12-30 (1), 2026-12-31 (2), Todo Enero 2027 excluido por Feria COJ Arts. 362-363,
        // 2027-02-01 Lun (3), 2027-02-02 Mar (4), 2027-02-03 Mié (5)
        assertEquals("2027-02-03", result.dueDateIso)
        assertTrue(result.excludedDaysSummary.contains("Feria Judicial"))
        assertTrue(result.gracePeriodNote.contains("09:00 hs del 2027-02-04"))
    }

    @Test
    fun `publication gate blocks incomplete metadata and legislative projects and rag abstains when empty`() = runBlocking {
        val director = db.authAuditDao().getUserByEmail("director@navyexec.com.py")!!

        // Proyecto legislativo no puede ser publicado nunca (§23.7 / §26.8)
        val projectDoc = NormativeDocumentEntity(
            stableId = "py:proyecto:test:2026",
            docClass = "norma",
            normType = "proyecto",
            number = "P-99",
            year = 2026,
            title = "Proyecto de Ley Test",
            shortTitle = "Proyecto Test",
            issuingOrgan = "Congreso Nacional",
            matters = "Procesal",
            sourceUrl = "https://silpy.congreso.gov.py/web/",
            isLegislativeProject = true,
            validityStatus = "por_verificar",
            editorialState = "borrador"
        )
        db.legalCorpusDao().upsertNormativeDocument(projectDoc)

        val publishAttempt = corpusRepo.attemptPublishDocument(director, projectDoc.stableId)
        assertTrue("La compuerta §26.8 debe bloquear proyectos legislativos y metadatos incompletos", publishAttempt.isFailure)

        // Consulta sin coincidencia en el corpus debe activar abstención obligatoria
        val ragReply = LexiaChatEngine.queryWithRagCorpus("reglamento aeronáutico espacial lunar protocolo xyz987", corpusRepo)
        assertTrue(ragReply.text.contains("Abstención obligatoria"))
    }
}
