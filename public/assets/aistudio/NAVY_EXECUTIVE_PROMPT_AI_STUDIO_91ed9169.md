# NAVY EXECUTIVE

## Documento maestro de instrucciones para Google AI Studio

### Transformación integral de una aplicación existente en una plataforma de gestión jurídica para estudios jurídicos del Paraguay

**Versión:** 1.0\
**Objeto:** instrucción principal para modificar una aplicación ya
creada.\
**Identidad visual:** Navy Executive --- Corporate Law Firm.\
**Jurisdicción principal:** República del Paraguay.\
**Idioma de interfaz:** español jurídico paraguayo.

------------------------------------------------------------------------

# INSTRUCCIÓN GENERAL PARA AI STUDIO

Actuá como arquitecto de software senior, ingeniero full-stack,
especialista UX/UI en SaaS empresarial y analista funcional de sistemas
jurídicos. Debés modificar la aplicación que ya existe en el proyecto de
Google AI Studio para convertirla en **NAVY EXECUTIVE**, una plataforma
integral de gestión de estudios jurídicos en Paraguay.

## Orden de ejecución obligatorio

1.  Inspeccioná el proyecto existente antes de modificarlo: estructura,
    framework, rutas, componentes, base de datos, autenticación,
    servicios, integraciones, variables de entorno y funcionalidades
    actuales.
2.  Conservá la infraestructura y los componentes reutilizables que
    funcionen correctamente.
3.  Eliminá o reemplazá las funciones que no correspondan al objetivo de
    gestión integral de un estudio jurídico.
4.  No reconstruyas desde cero si la aplicación existente puede
    adaptarse de forma segura.
5.  No elimines funciones útiles, datos, rutas ni integraciones sin
    identificar primero su finalidad y proponer una migración.
6.  Implementá la transformación en etapas verificables. No simules
    funciones que no tengan lógica real.
7.  Si una integración, credencial, servicio externo o dato no está
    disponible, construí la interfaz y el contrato técnico
    correspondiente, identificándolo claramente como pendiente de
    conexión. Nunca muestres una operación simulada como si se hubiera
    ejecutado.
8.  Antes de modificar datos reales, generá respaldo y definí una
    estrategia de migración reversible.
9.  Al terminar cada etapa, ejecutá pruebas funcionales, de permisos,
    seguridad, accesibilidad y persistencia.
10. No te limites a entregar recomendaciones: realizá los cambios en el
    código y en la aplicación, dentro de las capacidades y permisos
    disponibles en el entorno.

## Resultado exigido

La aplicación debe quedar convertida en un sistema de gestión jurídica
profesional, multiusuario y modular, con persistencia real, control de
acceso, trazabilidad y diseño corporativo. No debe quedar como una
plantilla estática, un prototipo visual ni un chatbot aislado.

**Nombre del producto:** NAVY EXECUTIVE\
**Descriptor:** Legal Practice Management System --- Paraguay\
**Propósito:** administrar clientes, expedientes, actuaciones, plazos,
audiencias, documentos, tareas, equipos, honorarios, costos y reportes
desde un único centro operativo.

------------------------------------------------------------------------

# PARTE I. TRANSFORMACIÓN FUNCIONAL DE LA APLICACIÓN

## 1. Objetivo y alcance

NAVY EXECUTIVE centraliza la operación del estudio jurídico durante todo
el ciclo de vida de cada asunto: desde la prospección y aceptación del
cliente hasta la apertura, gestión, seguimiento, cierre y archivo del
expediente.

La plataforma debe permitir que socios, abogados, asistentes y personal
administrativo trabajen sobre una misma estructura de información, con
permisos diferenciados y registro de cada operación relevante.

### Principios funcionales

-   Centralización: cada cliente, expediente, documento, actuación y
    tarea debe tener una ubicación identificable.
-   Trazabilidad: registrar quién creó, consultó, modificó, aprobó,
    compartió o eliminó información, con fecha y hora.
-   Seguridad: aplicar mínimo privilegio y acceso por expediente, área y
    rol.
-   Integridad: evitar duplicaciones, pérdida de versiones y
    modificaciones silenciosas.
-   Control procesal: registrar fechas, notificaciones, plazos,
    audiencias y actuaciones con su fundamento.
-   Interoperabilidad: permitir integraciones futuras con correo,
    calendarios, almacenamiento y firma electrónica.
-   Adaptabilidad: permitir despachos pequeños y firmas con múltiples
    áreas y usuarios.
-   Enfoque paraguayo: usar terminología, fueros, órganos, documentos y
    fuentes institucionales de Paraguay.

## 2. Navegación principal

La aplicación debe contar con un menú lateral persistente, adaptable a
escritorio, tablet y móvil:

1.  Dashboard Procesal
2.  Expedientes
3.  Clientes
4.  Agenda Jurídica
5.  Tareas
6.  Gestión Documental
7.  Notificaciones
8.  Colaboración Interna
9.  Reportes e Inteligencia Jurídica
10. Portal del Cliente
11. Automatización Procesal
12. Administración y Seguridad
13. Configuración

El menú debe mostrar únicamente los módulos autorizados para el usuario
autenticado. La navegación debe conservar el contexto del expediente
cuando el usuario pase entre sus pestañas.

------------------------------------------------------------------------

# 3. DASHBOARD PROCESAL

## Propósito

Panel ejecutivo para conocer la situación de la cartera jurídica y las
actividades que requieren atención.

### 3.1. Resumen general

-   Total de expedientes activos.
-   Expedientes cerrados.
-   Expedientes archivados.
-   Expedientes por abogado responsable.
-   Expedientes por especialidad o materia.
-   Expedientes por estado procesal.
-   Clientes activos y potenciales.
-   Tareas pendientes y vencidas.

### 3.2. Indicadores procesales

-   Plazos próximos a vencer.
-   Audiencias próximas.
-   Vencimientos críticos.
-   Expedientes sin actividad reciente.
-   Actuaciones pendientes.
-   Expedientes con documentación incompleta.
-   Tiempo promedio de gestión, calculado con criterios configurables.
-   Riesgos registrados por el responsable del caso.

Los indicadores de riesgo y probabilidad de éxito son herramientas de
apoyo. No deben presentarse como predicciones objetivas ni como
garantías de resultado. Deben mostrar autor, fecha, criterios y nivel de
incertidumbre.

### 3.3. Vista gerencial

-   Productividad por abogado.
-   Productividad por departamento.
-   Distribución de la cartera por materia.
-   Carga de trabajo por responsable.
-   Evolución mensual de expedientes.
-   Ingresos, honorarios y costos, solo para roles autorizados.

### 3.4. Centro de alertas

-   Plazos próximos.
-   Documentos pendientes.
-   Expedientes paralizados.
-   Audiencias reprogramadas.
-   Tareas vencidas.
-   Pagos u honorarios pendientes.
-   Errores de sincronización o integraciones.

Cada alerta debe permitir abrir el registro que la origina, identificar
su prioridad y marcar su atención, sin borrar el historial.

### 3.5. Mapa de casos

Permitir agrupar expedientes por ciudad, circunscripción, juzgado,
materia o cliente. La ubicación se mostrará únicamente cuando exista un
dato válido. No inferir domicilios ni geolocalizaciones.

------------------------------------------------------------------------

# 4. MÓDULO EXPEDIENTES

## Propósito

Módulo central para registrar, administrar y controlar cada asunto
jurídico.

### 4.1. Apertura inteligente

Formulario guiado con:

-   Número interno único y secuencial, configurable.
-   Fecha de apertura.
-   Cliente vinculado.
-   Materia y submateria.
-   Fuero o jurisdicción.
-   Área responsable.
-   Abogado responsable.
-   Equipo asignado.
-   Contraparte y demás intervinientes.
-   Objeto o descripción del asunto.
-   Prioridad.
-   Estado inicial.
-   Juzgado u órgano interviniente, cuando corresponda.
-   Número judicial o identificador externo, si existe.

La numeración interna no debe confundirse con el número oficial del
expediente judicial. Validar duplicados y permitir relacionar
identificadores externos.

### 4.2. Datos procesales

Cuando corresponda, registrar:

-   Número de expediente judicial.
-   Año.
-   Juzgado, tribunal u órgano.
-   Circunscripción judicial.
-   Secretaría.
-   Magistrado o autoridad interviniente.
-   Carátula.
-   Partes y calidad procesal.
-   Contraparte.
-   Fuero y materia.
-   Estado procesal.
-   Fecha de última actuación.
-   Próxima actuación prevista.

No exigir datos judiciales a asuntos extrajudiciales, consultas,
mediaciones o asesoramientos.

### 4.3. Cronología del caso

Línea de tiempo con:

-   Presentaciones.
-   Notificaciones.
-   Providencias.
-   Autos interlocutorios.
-   Sentencias.
-   Audiencias.
-   Recursos.
-   Acuerdos.
-   Reuniones.
-   Comunicaciones relevantes.
-   Cambios de estado.
-   Documentos vinculados.

Cada evento tendrá fecha, tipo, descripción, usuario que lo registró,
fuente documental y adjuntos. Diferenciar fecha del hecho, fecha de
carga y fecha de notificación.

### 4.4. Gestión estratégica

Ficha reservada para el equipo jurídico:

-   Objetivos del caso.
-   Teoría o hipótesis de trabajo.
-   Riesgos identificados.
-   Pruebas disponibles y pendientes.
-   Estrategia procesal.
-   Alternativas de negociación.
-   Próximos hitos.
-   Probabilidad estimada, si el abogado decide utilizarla, con
    justificación y advertencia de que no es garantía.

Las notas internas y estrategias nunca deben ser visibles en el portal
del cliente, salvo autorización expresa y específica.

### 4.5. Control de costos

-   Gastos asociados.
-   Tasas judiciales.
-   Honorarios pactados.
-   Honorarios facturados.
-   Pagos recibidos.
-   Saldos.
-   Costos operativos.
-   Comprobantes.
-   Historial de modificaciones.

Separar la información financiera de la información procesal mediante
permisos.

### 4.6. Expedientes relacionados

Permitir vincular asuntos por cliente, empresa, grupo económico,
contrato, litigio conexo o antecedente. La relación no debe conceder
automáticamente acceso a todos los expedientes vinculados.

### 4.7. Gestión de evidencias

Admitir fotografías, videos, audios, informes técnicos, archivos y
pruebas documentales. Registrar origen, fecha de recepción, responsable,
descripción, integridad del archivo y relación con el expediente. No
alterar el archivo original.

### 4.8. Estados del expediente

Configurar, como mínimo:

-   Prospecto.
-   Pendiente de apertura.
-   Activo.
-   En trámite.
-   En espera de actuación.
-   Suspendido.
-   En negociación.
-   Concluido.
-   Cerrado.
-   Archivado.

Los estados deben ser configurables y conservar historial. El cierre
requiere autorización según rol, motivo y checklist de cierre.

------------------------------------------------------------------------

# 5. AGENDA JURÍDICA

## Propósito

Planificar vencimientos, audiencias, reuniones, mediaciones y tareas,
con calendario compartido y recordatorios verificables.

### 5.1. Calendario centralizado

-   Vista diaria, semanal, mensual y anual.
-   Filtros por abogado, equipo, expediente, tipo de evento y prioridad.
-   Agenda personal y agenda compartida.
-   Sincronización externa solo cuando esté configurada y autorizada.

### 5.2. Control de audiencias

Registrar fecha, hora, órgano, juzgado, sala, modalidad, participantes,
expediente, documentación requerida, responsable y resultado. Permitir
registrar reprogramaciones sin sobrescribir la fecha original.

### 5.3. Reuniones

-   Reuniones con clientes.
-   Reuniones internas.
-   Mediaciones.
-   Negociaciones.
-   Entrevistas.
-   Reuniones con peritos u otros profesionales.

### 5.4. Recordatorios

-   Notificaciones dentro de la aplicación.
-   Correo electrónico.
-   Notificaciones push, si la plataforma y el dispositivo lo permiten.
-   Alertas escalonadas configurables.
-   Confirmación de entrega y registro de fallos.

No prometer avisos automáticos si no existe un proceso programado en el
servidor. El envío debe funcionar aunque el usuario no abra la
aplicación.

### 5.5. Tareas y coordinación

-   Asignación a abogados y asistentes.
-   Fecha de inicio y vencimiento.
-   Prioridad.
-   Estado.
-   Dependencias.
-   Responsable y supervisor.
-   Evidencia de cumplimiento.
-   Agenda compartida y carga laboral.

------------------------------------------------------------------------

# 6. GESTIÓN DOCUMENTAL

## Propósito

Repositorio seguro y ordenado de documentos jurídicos y administrativos.

### 6.1. Biblioteca documental

Categorías iniciales:

-   Demandas.
-   Contestaciones.
-   Recursos.
-   Escritos.
-   Contratos.
-   Poderes.
-   Dictámenes.
-   Resoluciones.
-   Sentencias.
-   Cédulas y notificaciones.
-   Informes.
-   Comprobantes.
-   Documentos del cliente.
-   Evidencias.

### 6.2. Versionado

-   Conservar versiones anteriores.
-   Identificar autor y fecha.
-   Registrar motivo del cambio.
-   Comparar versiones.
-   Restaurar versiones anteriores con auditoría.
-   Evitar sobrescribir el original.

### 6.3. Clasificación y búsqueda

Buscar por nombre, cliente, expediente, fecha, tipo, autor, etiquetas y
contenido indexado. Las etiquetas automáticas sugeridas por IA deben ser
confirmadas cuando puedan afectar la clasificación jurídica.

### 6.4. OCR jurídico

Leer documentos escaneados, extraer texto e indexarlo. Cada resultado
OCR debe conservar vínculo al archivo original. Los números de
expediente, artículos, fechas, montos, nombres, negaciones y plazos
requieren cotejo humano antes de ser usados como dato jurídico.

### 6.5. Firma electrónica

Preparar una capa de integración para proveedores y mecanismos
jurídicamente habilitados. Distinguir firma electrónica, firma digital y
aceptación interna. No afirmar que un documento está firmado o validado
si no existe comprobación técnica y jurídica.

### 6.6. Control de acceso

Permisos por usuario, equipo, área y expediente. Los enlaces compartidos
deben ser privados, revocables, limitados en alcance y con vencimiento
cuando corresponda. Prohibido usar identificadores previsibles como
único mecanismo de seguridad.

------------------------------------------------------------------------

# 7. NOTIFICACIONES

Centro único de alertas:

-   Procesales: plazos, audiencias, citaciones, resoluciones y
    notificaciones.
-   Administrativas: honorarios, facturas, pagos y documentos faltantes.
-   De equipo: nuevas tareas, vencimientos y asignaciones.
-   Técnicas: errores de sincronización, fallos de envío y accesos
    sospechosos.

Permitir configurar frecuencia, canal y prioridad. Registrar creación,
destinatario, canal, intentos, entrega, lectura y error. Una
notificación no sustituye la verificación de una notificación judicial
válida.

------------------------------------------------------------------------

# 8. COLABORACIÓN INTERNA

-   Departamentos y equipos especializados.
-   Asignación de responsables.
-   Notas privadas.
-   Observaciones jurídicas.
-   Comentarios vinculados al expediente.
-   Chat interno por expediente.
-   Historial de conversaciones.
-   Compartir documentos con permisos.
-   Tareas, fechas límite y seguimiento.

El chat interno debe estar separado de las comunicaciones del cliente.
No exponer notas, estrategia ni conversaciones internas a usuarios
externos.

------------------------------------------------------------------------

# 9. REPORTES E INTELIGENCIA JURÍDICA

### Reportes operativos

-   Casos abiertos y cerrados.
-   Expedientes por materia.
-   Cumplimiento de plazos.
-   Audiencias.
-   Actividad por abogado.
-   Tareas pendientes y vencidas.

### Reportes ejecutivos

-   Facturación por expediente.
-   Ingresos por cliente.
-   Rentabilidad por área.
-   Honorarios pendientes.
-   Costos por expediente.

### Analítica

-   Tendencias de carga de trabajo.
-   Productividad por abogado.
-   Duración de etapas.
-   Distribución de cartera.
-   Evolución mensual.

Los indicadores deben mostrar fórmula, período, filtros y fuente de
datos. No generar métricas con datos incompletos sin advertencia.

### Exportaciones

PDF, Excel y Word, según permisos. Los reportes exportados deben
registrar fecha, usuario, filtros y alcance. Aplicar anonimización
cuando corresponda.

------------------------------------------------------------------------

# 10. PORTAL DEL CLIENTE

Espacio independiente y seguro para cada cliente.

### Funciones

-   Consultar el estado de sus propios asuntos.
-   Ver actuaciones expresamente autorizadas.
-   Consultar próximas actividades compartibles.
-   Descargar documentos autorizados.
-   Cargar archivos.
-   Firmar mediante integración válida.
-   Enviar consultas y recibir respuestas.
-   Recibir notificaciones.

El cliente no puede acceder a notas internas, estrategia, comunicaciones
internas, información financiera no autorizada ni expedientes de
terceros. La autorización de acceso debe ser granular, revocable y
auditable.

------------------------------------------------------------------------

# 11. AUTOMATIZACIÓN PROCESAL

### Flujos

-   Alta de cliente.
-   Apertura de expediente.
-   Creación de carpeta.
-   Asignación de equipo.
-   Generación de tareas.
-   Configuración de recordatorios.
-   Seguimiento de hitos.
-   Cierre y archivo.

### Plantillas jurídicas

Demandas, contestaciones, recursos, contratos, poderes, dictámenes e
informes. Las plantillas deben ser editables, versionadas y revisadas.
Los artículos y citas normativas no deben quedar fijados sin
verificación.

### Reglas inteligentes

La IA puede sugerir tareas, clasificaciones y alertas. La ejecución de
acciones sensibles ---cierre, envío externo, firma, eliminación, cambio
de permisos o publicación de documentos--- requiere autorización humana
y controles de seguridad.

------------------------------------------------------------------------

# PARTE II. IDENTIDAD VISUAL NAVY EXECUTIVE

## 12. Concepto visual

**Corporate Law Firm.**

La experiencia debe transmitir la sala de control de una firma jurídica
corporativa internacional: sobriedad, jerarquía, precisión, confianza y
eficiencia.

### Paleta obligatoria

-   Azul marino: `#0B1F3A`
-   Azul premium: `#4D8EFF`
-   Blanco: `#FFFFFF`

Se permiten grises neutros para fondos secundarios, bordes, divisores y
textos auxiliares, sin desplazar la identidad azul marino, azul premium
y blanco.

### Lenguaje visual

-   Dashboard ejecutivo.
-   Tarjetas de indicadores.
-   Tablas profesionales de alta densidad.
-   Gráficos interactivos.
-   Líneas de tiempo procesales.
-   Calendarios corporativos.
-   Indicadores de prioridad y riesgo.
-   Paneles de actividad.
-   Glassmorphism moderado y funcional.
-   Sombras sutiles y bordes limpios.
-   Tipografía profesional y excelente legibilidad.

### Referencias de calidad visual

Deloitte, IBM, Thomson Reuters, SAP Legal Operations, Microsoft Dynamics
y Bloomberg Professional. Tomar como referencia la jerarquía de
información y el acabado corporativo, sin copiar marcas, logotipos ni
interfaces protegidas.

### Requisitos UX/UI

-   Diseño responsive real.
-   Sidebar contraíble.
-   Encabezado con búsqueda global, notificaciones y perfil.
-   Breadcrumbs.
-   Filtros persistentes.
-   Estados vacíos bien diseñados.
-   Skeletons de carga.
-   Mensajes de error comprensibles.
-   Confirmación antes de acciones destructivas.
-   Formularios con validación y guardado seguro.
-   Contraste y navegación por teclado.
-   No bloquear zoom ni ampliación en móviles.
-   No introducir scroll horizontal innecesario.
-   Mantener tablas utilizables en pantallas pequeñas.

La estética no debe perjudicar la lectura de documentos, la densidad de
datos ni la velocidad de trabajo.

------------------------------------------------------------------------

# PARTE III. PASO 1 --- ROLES, PERMISOS Y SEGURIDAD

## 13. Modelo RBAC

Implementar control de acceso basado en roles (RBAC), complementado con
restricciones por expediente, equipo, área y relación con el cliente.
Aplicar el principio de mínimo privilegio.

No basta con ocultar botones en el frontend: toda autorización debe
verificarse también en el backend o capa de datos.

### 13.1. Socio Director

**Responsabilidades:** supervisión estratégica, control financiero,
gestión global y asignación de recursos.

**Permisos:** - Acceso integral autorizado al sistema. - Ver todos los
expedientes. - Crear, modificar, reasignar y cerrar expedientes. -
Asignar abogados y equipos. - Consultar información financiera global. -
Aprobar honorarios. - Acceder a reportes ejecutivos. - Gestionar
usuarios y roles. - Configurar permisos. - Consultar auditorías.

### 13.2. Socio de Área

**Responsabilidades:** supervisar una práctica y coordinar equipos.

**Permisos:** - Ver expedientes de su área. - Asignar tareas. - Aprobar
documentos dentro de su competencia. - Revisar productividad del área. -
Generar reportes departamentales. - Supervisar abogados asociados. - No
administrar usuarios globales. - No modificar configuraciones
corporativas.

### 13.3. Abogado Senior

**Responsabilidades:** gestión de casos complejos y supervisión técnica.

**Permisos:** - Ver expedientes asignados o autorizados. - Crear
actuaciones. - Gestionar audiencias. - Cargar documentos. - Generar
reportes permitidos. - Delegar tareas. - Validar escritos dentro de su
competencia. - No consultar información financiera global.

### 13.4. Abogado Asociado

**Responsabilidades:** gestión operativa de expedientes.

**Permisos:** - Ver expedientes asignados. - Registrar actuaciones. -
Agendar audiencias. - Cargar documentos. - Elaborar escritos. -
Actualizar estados permitidos. - No aprobar cierres definitivos. - No
acceder a información financiera restringida.

### 13.5. Asistente Jurídico

**Responsabilidades:** soporte documental y procesal.

**Permisos:** - Cargar documentación. - Registrar vencimientos y
eventos. - Gestionar agenda. - Organizar expedientes autorizados. -
Generar recordatorios. - No modificar estrategia reservada. - No acceder
a información financiera.

### 13.6. Asistente Administrativo

**Permisos:** - Ver datos de clientes necesarios para su función. -
Emitir facturas. - Registrar pagos. - Gestionar documentación
administrativa. - Procesar honorarios autorizados. - No editar
actuaciones procesales. - No modificar contenido jurídico del
expediente.

### 13.7. Cliente

**Permisos:** - Ver sus propios expedientes habilitados. - Consultar
actuaciones autorizadas. - Descargar documentos compartidos. - Firmar
mediante mecanismo integrado. - Realizar consultas. - Recibir
notificaciones. - No acceder a notas internas. - No acceder a
información confidencial ni a expedientes ajenos.

### 13.8. Auditor Externo

**Permisos:** - Acceso de solo lectura a los registros expresamente
incluidos en el alcance de auditoría. - Consulta histórica. - Revisión
de trazabilidad. - Reportes regulatorios autorizados. - Sin modificación
ni eliminación. - Acceso temporal, limitado y revocable.

## 14. Matriz de permisos inicial

La matriz es una configuración inicial. Debe implementarse con permisos
granulares y no como una única condición general.

  -------------------------------------------------------------------------------------------------------------------------------
  Función       Socio      Socio Área    Senior         Asociado       Asistente     Administrativo    Cliente       Auditor
                Director                                               Jurídico                                      
  ------------- ---------- ------------- -------------- -------------- ------------- ----------------- ------------- ------------
  Ver           Todos      Su área       Asignados      Asignados      Autorizados   No, salvo datos   Propios       Alcance de
  expedientes                                                                        administrativos   autorizados   auditoría

  Crear         Sí         Sí            Según          Según          No            No                No            No
  expedientes                            autorización   autorización                                                 

  Registrar     Sí         Sí            Sí             Sí             Limitado      No                No            No
  actuaciones                                                                                                        

  Cerrar        Sí         Según         No por defecto No             No            No                No            No
  expedientes              competencia                                                                               

  Gestión       Global     Parcial       No             No             No            Administrativa    Solo lo       Según
  financiera                                                                                           autorizado    alcance

  Gestionar     Sí         No            No             No             No            No                No            No
  usuarios                                                                                                           

  Reportes      Sí         Área          Parcial        No             No            Financieros       Propios       Auditoría
  ejecutivos                                                                         limitados         autorizados   

  Ver notas     Según      Área          Asignados      Según permiso  No por        No                No            Solo si está
  internas      permiso                                                defecto                                       en alcance y
                                                                                                                     autorizado
  -------------------------------------------------------------------------------------------------------------------------------

## 15. Reglas técnicas de seguridad

-   Autenticación obligatoria para usuarios internos.
-   Autenticación reforzada para administradores y roles sensibles.
-   Gestión segura de sesiones y cierre de sesión.
-   Verificación de permisos en servidor.
-   Aislamiento de datos por organización o estudio jurídico.
-   Control de acceso por expediente.
-   Registro de auditoría inmutable o protegido contra alteraciones
    ordinarias.
-   Protección contra IDOR y acceso por identificadores manipulados.
-   Validación de propiedad de archivos antes de procesarlos.
-   Límites de frecuencia en formularios y endpoints.
-   Protección contra cargas maliciosas.
-   Cifrado en tránsito y, cuando la infraestructura lo permita, en
    reposo.
-   Copias de seguridad y procedimiento de recuperación.
-   Gestión segura de secretos y variables de entorno.
-   Política de retención, exportación y eliminación.
-   Revocación inmediata de permisos y enlaces compartidos.
-   Separación entre datos de clientes, información interna y datos
    normativos públicos.

Toda acción sensible debe registrar usuario, fecha, hora, entidad
afectada, operación, resultado y, cuando corresponda, motivo.

------------------------------------------------------------------------

# PARTE IV. PASO 2 --- CICLO DE VIDA DEL EXPEDIENTE

## 16. Flujo general obligatorio

Prospección\
↓\
Nuevo cliente\
↓\
Alta y verificación del cliente\
↓\
Apertura del expediente\
↓\
Asignación del equipo jurídico\
↓\
Planificación estratégica\
↓\
Ejecución procesal o extrajudicial\
↓\
Audiencias y actuaciones\
↓\
Seguimiento y control\
↓\
Cierre autorizado\
↓\
Archivo inteligente

## 17. Etapas del flujo

### Etapa 1. Prospección

Actividades: - Registrar oportunidad. - Reunión inicial. - Análisis
preliminar. - Verificación de conflicto de intereses. - Presupuesto y
propuesta de servicios.

Resultado: oportunidad aceptada o rechazada, con motivo y responsable.

### Etapa 2. Alta del cliente

Actividades: - Datos personales o empresariales estrictamente
necesarios. - Datos de contacto. - Identificación y documentación
pertinente. - Representantes y autorizados. - Contrato de servicios. -
Consentimientos o bases jurídicas que correspondan.

Resultado: ficha de cliente creada, con controles de privacidad.

### Etapa 3. Apertura del expediente

Datos: - Número interno. - Materia. - Área responsable. - Tipo de
asunto. - Juzgado u órgano, si corresponde. - Contraparte. -
Responsable. - Cliente. - Descripción y objeto.

Automatizaciones: - Crear carpeta digital privada. - Vincular cliente y
equipo. - Generar tareas iniciales. - Configurar agenda. - Proponer
alertas. - Aplicar permisos.

### Etapa 4. Asignación del equipo

Participantes: - Socio responsable. - Abogado líder. - Abogados
asociados. - Asistente jurídico. - Personal adicional autorizado.

Automatizaciones: - Aplicar permisos por función. - Crear tareas. -
Notificar asignaciones. - Registrar aceptación o rechazo de la
asignación.

### Etapa 5. Estrategia del caso

Registrar: - Objetivos. - Hechos relevantes. - Cuestiones jurídicas. -
Pruebas disponibles y pendientes. - Riesgos. - Plan de actuación. -
Alternativas. - Próximos hitos.

Resultado: hoja estratégica reservada, con autor, fecha y versiones.

### Etapa 6. Gestión procesal o extrajudicial

Registro permanente de: - Presentaciones. - Notificaciones. -
Audiencias. - Resoluciones. - Recursos. - Acuerdos. - Comunicaciones. -
Gestiones administrativas.

Control: - Fechas. - Vencimientos. - Plazos. - Tareas. - Documentación
pendiente.

El sistema debe diferenciar fecha de notificación, fecha de carga, fecha
de vencimiento y plazo de gracia. No calcular un plazo sin identificar
fuero, regla aplicable, calendario y fuente.

### Etapa 7. Seguimiento

Indicadores: - Estado actual. - Próximas actividades. - Actividad
reciente. - Tareas. - Costos autorizados. - Riesgos documentados.

Alertas: - Retrasos. - Tareas críticas. - Plazos próximos. - Falta de
documentación. - Riesgos que requieren revisión.

### Etapa 8. Cierre

Causales posibles: - Sentencia firme. - Acuerdo. - Archivo. -
Desistimiento. - Cumplimiento del objeto. - Finalización del servicio. -
Otra causa documentada.

Actividades: - Informe final. - Liquidación. - Revisión de documentos. -
Verificación de tareas pendientes. - Comunicación al cliente. - Encuesta
de satisfacción, si corresponde. - Aprobación de cierre por rol
autorizado.

No cerrar automáticamente un expediente por inactividad o por una
inferencia de IA.

### Etapa 9. Archivo inteligente

-   Conservación documental.
-   Índice histórico.
-   Consulta restringida.
-   Búsqueda.
-   Política de retención.
-   Registro de accesos.
-   Restauración según permisos.

El archivo no significa eliminación. La eliminación debe tener política,
base jurídica, autorización y registro independiente.

------------------------------------------------------------------------

# PARTE V. INSTRUCCIÓN 2 --- FUENTES OFICIALES Y MÉTODO JURÍDICO PARAGUAYO

## 18. Objetivo de la capa jurídica

NAVY EXECUTIVE debe incorporar un repositorio jurídico paraguayo que
permita consultar legislación, decretos, acordadas, resoluciones,
jurisprudencia y normativa institucional. Esta capa debe estar integrada
con la gestión documental y el trabajo del abogado, pero separada de los
datos privados de los clientes.

La aplicación no debe confundir: - Fuente oficial con fuente privada. -
Texto publicado con norma vigente. - Proyecto de ley con ley
promulgada. - Texto original con texto consolidado. - Resolución
judicial con norma general. - Detección automática de una modificación
con validación jurídica de esa modificación.

El informe técnico-jurídico adjunto es un borrador de revisión
profesional de diciembre de 2026. Su directorio indica el estado de
consulta de cada portal en esa fecha; no acredita por sí solo
disponibilidad actual, vigencia de normas ni exactitud jurídica de todos
los registros. Por tanto, los conectores deben comprobar disponibilidad
y contenido al implementarse.

## 19. Jerarquía operativa de fuentes

Implementar la siguiente clasificación, conforme a la estrategia del
documento de fuentes:

### Nivel 1. Publicación oficial

**Gaceta Oficial de la República del Paraguay**\
https://www.gacetaoficial.gov.py/

Función: - Cotejar texto publicado. - Registrar fecha y edición. -
Conservar respaldo de publicación. - Contrastar la promulgación y
publicación.

La aplicación debe conservar número de edición, fecha, sección, páginas
y URL, cuando estén disponibles. No atribuir autenticidad a una copia o
consolidación que no haya sido cotejada.

### Nivel 2. Compilaciones y repositorios oficiales

**Biblioteca y Archivo Central del Congreso Nacional (BACN)**\
https://www.bacn.gov.py/\
Legislación paraguaya: https://www.bacn.gov.py/leyes-paraguayas

**Corte Suprema de Justicia --- Base de legislación**\
https://www.csj.gov.py/legislacion

**Portal de Normas y Decretos de la Presidencia**\
https://decretos.presidencia.gov.py/

Función: - Localizar textos digitales. - Contrastar versiones. -
Identificar antecedentes y modificaciones. - Recuperar decretos y
referencias normativas.

La BACN y la base de legislación de la CSJ deben utilizarse como
repositorios institucionales de consulta. La Gaceta Oficial es la
referencia prioritaria para cotejar la publicación oficial.

### Nivel 3. Organismos emisores y fuentes jurisdiccionales

**Poder Judicial:** https://www.pj.gov.py/\
**Jurisprudencia CSJ:** https://www.csj.gov.py/jurisprudencia/\
**Base de jurisprudencia CSJ:**
https://www.pj.gov.py/contenido/2753-base-de-jurisprudencia-de-la-corte-suprema-de-justicia/2753\
**Acordadas digitales:** https://www.pj.gov.py/acordadas-digitales\
**Consulta de reglamentaciones CSJ:**
https://www.csj.gov.py/par97017/reglamentaciones/modulos/consulta.asp?tipo=Acordada%29\
**Biblioteca Virtual del IIJ:** https://www.pj.gov.py/ebook/

**Poder Legislativo y seguimiento:** - SILpy:
https://silpy.congreso.gov.py/web/ - API de datos abiertos:
https://datos.congreso.gov.py/opendata/api - Datos abiertos v2:
https://datosv2.congreso.gov.py/web/ - Senado:
https://www.senado.gov.py/ - Diputados: https://www.diputados.gov.py/

**Organismos y reguladores identificados en el documento:** - DNIT ---
Normativas:
https://www.dnit.gov.py/web/portal-institucional/normativas - Banco
Central del Paraguay: https://www.bcp.gov.py/ - BCP --- Resoluciones:
https://www.bcp.gov.py/resoluciones - CONATEL:
https://www.conatel.gov.py/ - MTESS: https://www.mtess.gov.py/ - DNCP:
https://www.contrataciones.gov.py/ - DNCP --- Marco legal:
https://contrataciones.gov.py/buscador/marco-legal.html - MADES ---
Resoluciones: https://www.mades.gov.py/resoluciones/ - SEPRELAD ---
Resoluciones: https://www.seprelad.gov.py/resoluciones/ - DINAPI ---
Resoluciones: https://www.dinapi.gov.py/resoluciones/ - CONACOM ---
Normativa: https://conacom.gov.py/normativa/ - MITIC --- Resoluciones:
https://mitic.gov.py/resoluciones/ - MITIC --- Marco legal:
https://mitic.gov.py/marco-legal/ - INCOOP: https://www.incoop.gov.py/ -
IPS --- Resoluciones:
https://portal.ips.gov.py/sistemas/ipsportal/resoluciones.php - Catastro
--- Resoluciones: https://www.catastro.gov.py/resoluciones - SEDECO:
https://sedeco.gov.py/ - Ministerio de Relaciones Exteriores ---
Tratados: https://www.mre.gov.py/tratados/public_web/Tratadosv2.aspx

**Control, justicia y electoral:** - Contraloría General de la
República: https://www.contraloria.gov.py/ - Ministerio Público:
https://www.ministeriopublico.gov.py/ - Ministerio de la Defensa
Pública: https://www.mdp.gov.py/ - Tribunal Superior de Justicia
Electoral: https://www.tsje.gov.py/ - Biblioteca TSJE:
https://tsje.gov.py/biblioteca.html - Jurado de Enjuiciamiento de
Magistrados: https://www.jem.gov.py/ - Consejo de la Magistratura:
https://www.consejomagistratura.gov.py/

**Normativa municipal:** - Municipalidad de Asunción --- Ordenanzas:
https://www.asuncion.gov.py/ordenanzas - Junta Municipal de Asunción ---
Ordenanzas: https://jma.gov.py/ordenanzas/

**Universidad Nacional de Asunción:** - UNA: https://www.una.py/ -
Disposiciones legales UNA:
https://www.una.py/la-universidad/disposiciones-legales - Consejo
Superior Universitario: https://csu.una.py/ - Actas CSU:
http://www2.una.py/actas_csu/inicio

La normativa universitaria debe clasificarse como ámbito universitario y
por órgano emisor. Para asuntos de la UNA, priorizar el Estatuto,
reglamentos y resoluciones oficiales de la UNA y del Consejo Superior
Universitario, sin confundir prácticas administrativas con disposiciones
normativas.

### Nivel 4. Datos abiertos y seguimiento legislativo

La API del Congreso y SILpy sirven para descubrir leyes, proyectos,
autores, trámites, dictámenes y adjuntos. No sustituyen la publicación
oficial ni acreditan por sí solos vigencia.

La documentación del informe identifica como base de API:
https://datos.congreso.gov.py/opendata/api/data/

Rutas documentadas en el informe: - Leyes: `ley`, `ley/{id}`,
`ley/anho/{año}`. - Proyectos: `proyecto`, `proyecto/{id}`, y recursos
asociados como autores, tramitaciones, dictámenes, adjuntos y detalle. -
Sesiones y períodos: recursos `sesion` y `periodo`. - Parlamentarios:
recursos `parlamentario`. - Comisiones: recursos `comision`.

La API no fue probada en el informe. Antes de integrarla, verificar
endpoints, paginación, límites, licencia, autenticación y formato real.
El informe indica licencia CC BY 4.0 para los datos abiertos del
Congreso: conservar atribución y revisar las condiciones aplicables.

### Nivel 5. Fuentes privadas

vLex, Justia y otros editores privados pueden utilizarse únicamente para
contraste o localización auxiliar. No deben desplazar la fuente oficial,
ni presentarse como publicación oficial. No copiar sumarios,
concordancias, anotaciones o bases protegidas de terceros sin
autorización.

## 20. Reglas de conflicto y validación

1.  Ante discrepancia textual, priorizar el texto cotejado con la
    publicación oficial.
2.  Registrar la discrepancia y suspender la publicación del registro
    hasta su revisión.
3.  No considerar vigente una norma solo porque aparece en BACN, CSJ, un
    buscador o una base privada.
4.  No declarar derogación tácita por decisión automática de IA.
5.  La IA puede proponer relaciones normativas, pero un abogado debe
    validarlas.
6.  La ley especial y la general deben analizarse conforme a la materia
    y a las reglas aplicables; la posterioridad por sí sola no basta
    para marcar derogación.
7.  Una declaración de inconstitucionalidad debe registrarse con su
    alcance y efectos, sin convertirla automáticamente en derogación
    general.
8.  Conservar las redacciones históricas para permitir consultas según
    la fecha de los hechos.
9.  Los proyectos legislativos deben permanecer separados del corpus de
    normas promulgadas.
10. Si no existe fuente verificable, el sistema debe abstenerse de
    afirmar el contenido o la vigencia.

## 21. Calendario de vigilancia normativa

Configurar tareas programadas, con registro de ejecución y alertas de
fallos:

  -----------------------------------------------------------------------
  Fuente                  Frecuencia propuesta    Objetivo
  ----------------------- ----------------------- -----------------------
  Gaceta Oficial          Cada día hábil          Detectar nuevas
                                                  publicaciones y
                                                  ediciones

  API del Congreso        Diaria                  Detectar leyes y
                                                  proyectos; indexar
                                                  proyectos aparte

  Portal de Normas y      Diaria                  Detectar decretos y
  Decretos                                        cambios de estado

  Acordadas CSJ           Diaria                  Detectar disposiciones
                                                  que incidan en trámites
                                                  y plazos

  Jurisprudencia CSJ      Semanal                 Detectar fallos nuevos
                                                  y criterios relevantes

  Entes y reguladores     Semanal                 Detectar resoluciones
                                                  de organismos
                                                  priorizados

  UNA, municipios y TSJE  Mensual                 Detectar reglamentos,
                                                  resoluciones y
                                                  ordenanzas

  Conciliación BACN y CSJ Mensual                 Detectar faltantes y
                                                  diferencias
  -----------------------------------------------------------------------

Las frecuencias son objetivos operativos, no una afirmación de que todos
los sitios tengan API, RSS o acceso automatizado. Si un portal no
permite automatización o no responde, activar revisión manual y
documentar la limitación.

## 22. Flujo de actualización normativa

Implementar el siguiente procedimiento:

1.  **Descubrimiento:** detectar una publicación nueva o modificada.
2.  **Conservación:** guardar el original descargado, URL, fecha y hora
    de captura.
3.  **Integridad:** calcular SHA-256 y controlar duplicados por tipo,
    número, año y órgano.
4.  **Extracción:** obtener texto nativo o aplicar OCR. El texto OCR
    debe cotejarse con la imagen.
5.  **Estructuración:** dividir por libro, título, capítulo, artículo,
    inciso, disposición o anexo, con identificadores estables.
6.  **Detección de relaciones:** la IA propone modificaciones,
    derogaciones, ampliaciones, reglamentaciones o correcciones.
7.  **Validación jurídica:** un abogado acepta, corrige o rechaza cada
    propuesta. Sin validación, no cambia el estado jurídico del
    registro.
8.  **Publicación versionada:** agregar la nueva versión sin
    sobrescribir la anterior, reindexar y notificar a los usuarios.

## 23. Reglas jurídicas que debe imponer el sistema

### 23.1. Publicación no equivale a vigencia

Registrar separadamente sanción, promulgación, publicación y entrada en
vigor. Si la fecha de entrada en vigor se calcula y no se ha confirmado,
marcarla como estimada.

### 23.2. Derogación tácita

La IA solo propone. La decisión debe ser revisada y validada
jurídicamente.

### 23.3. Ley especial y ley general

No marcar derogación por posterioridad automática. Exigir análisis de
materia, alcance y relación normativa.

### 23.4. Control de constitucionalidad

Registrar tribunal, sala, resolución, fecha, artículos afectados,
sentido, alcance y URL. Distinguir el efecto en el caso concreto de una
derogación normativa.

### 23.5. Redacciones históricas

Conservar las versiones anteriores y permitir consulta del texto
aplicable a una fecha determinada, sujeto a revisión del régimen de cada
materia.

### 23.6. Prelación normativa

Registrar el nivel de prelación correspondiente conforme al artículo 137
de la Constitución Nacional, sin permitir que la IA altere el orden
normativo.

### 23.7. Proyectos legislativos

Separar completamente proyectos, leyes sancionadas, promulgadas,
publicadas y vigentes. Un proyecto nunca debe aparecer como norma
vigente.

### 23.8. Sin fuente no hay respuesta

Si el corpus no contiene un pasaje verificable, la IA debe indicar que
no encontró la norma o el texto en la base consultada. No debe completar
con memoria del modelo.

## 24. Reglas específicas para cálculo de plazos

El módulo de agenda y vencimientos debe tratar los plazos como una
función jurídica configurable por fuero, procedimiento, órgano y
supuesto. No aplicar una regla civil a todos los fueros.

El informe de fuentes identifica, para el Código Procesal Civil (Ley
1337/88), entre otros, los siguientes puntos que deben verificarse en su
texto vigente y concordado antes de codificarse:

-   Art. 145: carácter perentorio e improrrogable de los plazos legales
    y judiciales para las partes.
-   Art. 146: plazo supletorio cuando no existe plazo legal o judicial.
-   Art. 147: cómputo, exclusión del día de notificación y de días
    inhábiles; en plazos comunes, referencia a la última notificación.
-   Art. 148: abreviación convencional por manifestación expresa y
    escrita.
-   Art. 149: ampliación por distancia.
-   Art. 150: presentación hasta las 9:00 del día hábil siguiente al
    vencimiento, según el texto consultado en el informe.

**Advertencia obligatoria:** el informe señala que estos artículos no
fueron cotejados con una versión concordada completa ni con todas las
acordadas aplicables. Además, refiere una Ley 7663/2026 que modifica
otros artículos del CPC, pero cuyo texto digital y vigencia no fueron
verificados. Por lo tanto, AI Studio no debe asumir que la transcripción
del informe es suficiente para activar un motor definitivo de cómputo.

El sistema debe: - Solicitar fuero y tipo de procedimiento. - Registrar
acto que inicia el plazo y fecha de notificación. - Diferenciar plazo
individual y común. - Excluir días inhábiles según calendario
validado. - Considerar feria judicial únicamente donde corresponda. -
Considerar feriados, asuetos y suspensiones oficiales. - Aplicar
ampliación por distancia solo si la regla aplicable fue verificada. -
Separar fecha de vencimiento y plazo de gracia. - Mostrar cómputo día
por día y fundamento. - Mostrar la fuente y versión normativa. -
Permitir revisión y corrección por abogado. - Registrar quién confirmó
el cálculo. - Mantener alertas independientes del acceso del usuario a
la aplicación.

El informe cita los arts. 362 y 363 del Código de Organización Judicial
(Ley 879/81) sobre feria judicial y excepciones. El régimen penal y
cualquier otro régimen especial debe verificarse por separado. No
extender automáticamente la feria ni las reglas del CPC a todos los
fueros.

**No implementar como regla por defecto** una hora límite de las 18:00
ni una calculadora universal. No dar por correcto un vencimiento sin
mostrar el fundamento y las exclusiones utilizadas.

## 25. Reglas para respuestas de IA y redacción jurídica

La IA jurídica debe trabajar con recuperación documental (RAG) sobre un
corpus versionado y validado.

Toda respuesta jurídica sustantiva debe: - Recuperar pasajes
pertinentes. - Identificar norma, número, año y artículo. - Mostrar
versión y estado de validación. - Mostrar URL exacta y fecha de
verificación. - Distinguir texto oficial, consolidación no oficial,
jurisprudencia y análisis. - Comprobar automáticamente que la cita
exista en el corpus. - Abstenerse si no existe evidencia suficiente. -
No inventar artículos, incisos, acordadas, fallos, fechas ni
carátulas. - No atribuir a un tribunal una doctrina que no surge de la
resolución. - No presentar una inferencia como texto legal. - Permitir
que el abogado abra la fuente original.

### Etiquetas de contenido

Usar etiquetas visibles: - **Texto oficial cotejado** - **Texto digital
de repositorio oficial --- pendiente de cotejo** - **Texto consolidado
no oficial** - **Jurisprudencia oficial** - **Proyecto legislativo** -
**Análisis de IA --- requiere revisión** - **Registro por verificar**

Un texto consolidado por la aplicación debe identificarse como **"texto
consolidado no oficial"**, con referencia a cada fuente y versión de
origen.

### Redacción de documentos

La IA puede asistir en demandas, contestaciones, recursos, contratos,
dictámenes, informes y notas. Antes de generar un documento debe
identificar jurisdicción, fuero, finalidad, destinatario, hechos
disponibles, pretensión y documentos fuente. Si faltan datos esenciales,
solicitar únicamente los necesarios o marcarlos como pendientes; no
inventarlos.

Los artículos y citas deben insertarse únicamente desde el corpus
validado. El usuario abogado conserva la revisión y aprobación final
antes de presentar, firmar o enviar.

------------------------------------------------------------------------

# PARTE VI. METADATOS JURÍDICOS Y ESTRUCTURA DEL CORPUS

## 26. Esquema de metadatos

Implementar el esquema de metadatos jurídicos del informe adjunto como
propuesta interna versión 0.1. No presentarlo como estándar oficial. Un
registro por documento y versiones por artículo o unidad normativa.

Los datos desconocidos deben quedar vacíos o `null`. Nunca completarlos
por inferencia.

### 26.1. Identificación

Campos: - `id`: identificador estable, por ejemplo `py:ley:7593:2025`. -
`clase_documento`: norma o jurisprudencia. - `tipo_norma`: constitución,
tratado, ley, código, decreto ley, decreto, resolución, acordada,
ordenanza, estatuto, reglamento u otro. - `numero`. - `anio`. -
`titulo`. - `titulo_corto`. - `organo_emisor`. - `jurisdiccion`. -
`ambito_territorial`: nacional, departamental, municipal o
universitario. - `materias`. - `nivel_prelacion_cn137`. -
`ids_externos`: identificadores Gaceta, BACN, CSJ o SILpy.

### 26.2. Fechas y publicación

-   `sancion`.
-   `promulgacion`.
-   `publicacion`.
-   `entrada_vigor`.
-   `entrada_vigor_estimada`.
-   `regla_vigencia`.
-   `fin_vigencia`.
-   `publicacion_oficial`: medio, número de edición, sección, páginas,
    URL y estado de cotejo.

Las fechas de sanción, promulgación y publicación son hechos distintos.

### 26.3. Estado de vigencia

Valores permitidos: - `por_verificar` - `publicada_no_vigente` -
`vigente` - `vigente_con_modificaciones` - `suspendida` -
`derogada_parcialmente` - `derogada` - `vigencia_agotada`

El fundamento debe incluir norma y artículo, salvo cuando el estado sea
`por_verificar`. La fecha y persona que verificó deben registrarse para
los estados confirmados.

### 26.4. Relaciones normativas y constitucionalidad

Registrar: - Tipo de relación: modifica, amplía, deroga, reglamenta,
corrige, aprueba o ratifica, concordancia. - Sentido: activa o pasiva. -
Identificador de la norma relacionada. - Forma: expresa, tácita o no
aplica. - Artículos de origen y afectados. - Fecha de efecto. - Estado:
pendiente, validada o rechazada. - Persona que validó.

Solo las relaciones validadas pueden afectar el estado jurídico mostrado
por la aplicación.

Para control constitucional, registrar resolución, sala, fecha,
artículos, sentido, alcance ---incluido el alcance de caso concreto--- y
URL.

### 26.5. Texto estructurado y procedencia

-   Unidades: libro, título, capítulo, artículo, inciso, disposición o
    anexo.
-   Identificador estable de cada unidad.
-   Unidad superior.
-   Versiones del texto.
-   `vigente_desde`.
-   `vigente_hasta`.
-   `norma_origen`.
-   `sha256_texto`.
-   URL exacta de fuente.
-   Nivel de fuente.
-   Fecha y hora de captura.
-   Método de extracción: API, HTML, PDF nativo, OCR o manual.
-   SHA-256 del archivo.
-   Ruta del original.
-   Licencia y atribución.
-   Discrepancias.

### 26.6. Extensiones de jurisprudencia y universidad

Jurisprudencia: - Tribunal. - Tipo de resolución: Acuerdo y Sentencia,
S.D., A.I., resolución u otro. - Número. - Fecha. - Sala. -
Circunscripción. - Carátula anonimizada cuando corresponda. - Voces. -
Normas aplicadas. - Sentido. - Firmeza: firme, recurrida o no consta. -
Sumario y autor del sumario: oficial, editorial o IA revisado.

Normativa universitaria: - Órgano. - Unidad académica. - Número de
resolución. - Acta. - Fecha de sesión.

### 26.7. Privacidad y revisión editorial

-   `contiene_datos_personales`: sí/no.
-   `involucra_ninos_o_adolescentes`: sí/no.
-   `estado_anonimizacion`: no requiere, pendiente, anonimizado o
    validado.
-   `base_juridica`.
-   `revision_editorial.estado`: borrador, en revisión, publicado o
    retirado.
-   Revisor.
-   Fecha.
-   Observaciones.

### 26.8. Compuerta obligatoria de publicación

Impedir el estado `publicado` si falta cualquiera de estos requisitos: -
Revisor identificado. - Fecha de revisión. - Huella SHA-256 del
archivo. - Fecha de captura. - Relaciones normativas resueltas o
correctamente pendientes sin efecto jurídico. - Anonimización validada o
constancia de que no es requerida. - URL de procedencia. - Verificación
de coherencia de fechas. - Validación jurídica del contenido.

La lógica del sistema debe comprobar integridad referencial, coherencia
temporal y exactitud. La IA no puede autoaprobar su propio resultado.

------------------------------------------------------------------------

# PARTE VII. PRIVACIDAD, SECRETO PROFESIONAL Y DATOS PERSONALES

## 27. Requisitos de protección

Diseñar la plataforma conforme a la normativa paraguaya aplicable y
preparar la arquitectura para la Ley 7593/2025, cuyo informe adjunto
indica entrada en vigor luego de 24 meses desde su publicación oficial.
La fecha exacta y el régimen aplicable en cada momento deben verificarse
antes de implementar obligaciones concretas.

El informe identifica, entre otros: - Ley 7593/2025: tratamiento de
datos personales, bases jurídicas, transferencias internacionales y
entrada en vigor diferida. - Ley 5282/2014: acceso a la información
pública en el ámbito correspondiente. - Ley 1328/98, art. 8, num. 2:
textos oficiales de carácter legislativo, administrativo o judicial no
protegidos por derecho de autor, con obligación de respetar el texto y
citar la fuente. - Ley 1680/01, art. 29, según modificación de la Ley
6083/2018: restricciones de publicación de datos identificatorios de
niños y adolescentes en los supuestos previstos.

Estas referencias proceden del informe técnico-jurídico adjunto y deben
cotejarse con sus textos oficiales antes de utilizarlas como dictamen de
vigencia o interpretación definitiva.

### Reglas operativas

-   Minimizar los datos personales almacenados.
-   Documentar la base jurídica del tratamiento.
-   Separar datos de clientes de corpus normativo público.
-   No enviar documentos ni datos identificables a servicios externos de
    IA sin autorización y garantías adecuadas.
-   Evaluar transferencias internacionales y ubicación del alojamiento.
-   Anonimizar resoluciones y documentos cuando corresponda.
-   Aplicar protección reforzada a información de niños y adolescentes.
-   Restringir el acceso por necesidad funcional.
-   Permitir rectificación, exportación o eliminación cuando corresponda
    jurídicamente.
-   Definir plazos de conservación.
-   Registrar accesos y operaciones.
-   Informar con claridad qué datos se comparten y con quién.

El secreto profesional debe ser una consideración de diseño transversal.
La configuración predeterminada debe ser privada.

------------------------------------------------------------------------

# PARTE VIII. PASO 3 --- PLAN DE IMPLEMENTACIÓN

## 28. Fase 1: Descubrimiento y análisis

**Duración estimada:** 2 a 4 semanas.

Objetivos: - Auditar aplicación existente. - Relevar procesos. -
Identificar usuarios y roles. - Definir permisos. - Identificar datos y
riesgos. - Inventariar integraciones. - Definir arquitectura objetivo.

Entregables: - Mapa de procesos. - Inventario funcional y técnico. -
Requerimientos. - Matriz de roles y permisos. - Modelo de datos
inicial. - Plan de migración y respaldo. - Registro de riesgos.

## 29. Fase 2: Diseño UX/UI

**Duración estimada:** 3 a 5 semanas.

Objetivos: - Diseñar experiencia. - Definir navegación. - Diseñar
componentes. - Validar responsive. - Prototipar flujos principales.

Entregables: - Wireframes. - Prototipos. - Diseño visual Navy
Executive. - Sistema de componentes. - Pantallas de dashboard,
expedientes, agenda, documentos y administración.

## 30. Fase 3: Desarrollo MVP

**Duración estimada:** 8 a 12 semanas.

Módulos mínimos: - Autenticación. - Usuarios y roles. - Clientes. -
Expedientes. - Agenda. - Tareas. - Documentos. - Notificaciones. -
Auditoría básica.

Objetivo: versión operativa con persistencia real, permisos de servidor
y pruebas de uso.

## 31. Fase 4: Integraciones

**Duración estimada:** 4 a 6 semanas.

Integraciones recomendadas, sujetas a disponibilidad, credenciales y
condiciones del proveedor: - Correo electrónico. - Microsoft 365. -
Google Workspace. - WhatsApp Business. - Firma electrónica o digital. -
Facturación electrónica. - Almacenamiento seguro.

No mostrar como activa una integración que no haya superado pruebas
reales.

## 32. Fase 5: Inteligencia y analítica

**Duración estimada:** 4 a 8 semanas.

Módulos: - Dashboard ejecutivo. - KPI. - Reportes avanzados. - Analítica
documental. - Asistencia para seguimiento procesal. - Sugerencias de
tareas. - Búsqueda semántica. - RAG jurídico con corpus versionado.

La predicción de carga laboral y cualquier indicador probabilístico
deben mostrar sus límites y no sustituir decisiones profesionales.

## 33. Fase 6: Capacitación y despliegue

Capacitación por perfil:

**Socios:** indicadores, reportes, cartera y gestión estratégica.\
**Abogados:** expedientes, actuaciones, documentos, agenda y asistencia
jurídica.\
**Asistentes:** tareas, agenda, documentación y alertas.\
**Administración:** clientes, facturación, pagos y reportes autorizados.

Despliegue: - Ambiente de pruebas. - Piloto con usuarios
seleccionados. - Migración controlada. - Validación de permisos. -
Ajustes. - Producción. - Monitoreo y plan de reversión.

## 34. Fase 7: Evolución continua

Mejoras: - IA para seguimiento procesal. - Resúmenes automáticos de
expedientes. - Detección de documentos y actuaciones. - Sugerencias de
vencimientos con validación. - Generación asistida de escritos. - Portal
avanzado de clientes. - Aplicación móvil. - Integración ampliada con
fuentes oficiales. - Analítica y automatización.

------------------------------------------------------------------------

# PARTE IX. ARQUITECTURA TÉCNICA Y MODELO DE DATOS

## 35. Arquitectura lógica recomendada

Separar la solución en capas:

1.  **Frontend:** interfaz responsive, navegación, formularios, paneles
    y visualizaciones.
2.  **Autenticación y autorización:** identidad, sesiones, RBAC y
    permisos por recurso.
3.  **Backend/API:** reglas de negocio, validaciones, procesos y
    operaciones.
4.  **Base de datos:** datos transaccionales, relaciones e historial.
5.  **Almacenamiento documental:** archivos originales, versiones,
    metadatos y permisos.
6.  **Motor de búsqueda:** búsqueda textual y, cuando se implemente,
    semántica/vectorial.
7.  **Capa de IA:** modelos, RAG, OCR, clasificación y generación
    asistida.
8.  **Conectores externos:** fuentes oficiales, correo, calendario,
    firma y facturación.
9.  **Procesos programados:** sincronización, recordatorios, alertas,
    respaldos y tareas recurrentes.
10. **Auditoría y observabilidad:** logs, métricas, errores,
    trazabilidad y alertas técnicas.

No asumir una tecnología específica sin auditar el proyecto. Adaptar la
arquitectura al stack ya instalado cuando sea viable. Evitar introducir
dependencias innecesarias.

## 36. Entidades mínimas de datos

Diseñar relaciones y claves consistentes para, como mínimo:

-   Organización/Estudio.
-   Usuario.
-   Rol.
-   Permiso.
-   Usuario-Rol.
-   Cliente.
-   Contacto.
-   Expediente.
-   Parte/Interviniente.
-   Equipo de expediente.
-   Actuación.
-   Evento procesal.
-   Plazo.
-   Audiencia.
-   Tarea.
-   Reunión.
-   Documento.
-   Versión documental.
-   Carpeta.
-   Evidencia.
-   Comentario interno.
-   Mensaje.
-   Notificación.
-   Honorario.
-   Factura.
-   Pago.
-   Gasto.
-   Reporte.
-   Registro de auditoría.
-   Fuente jurídica.
-   Documento normativo.
-   Unidad normativa.
-   Versión normativa.
-   Relación normativa.
-   Resolución judicial.
-   Captura de fuente.
-   Validación editorial.

Cada entidad debe tener identificador estable, fechas de creación y
modificación, organización propietaria y reglas de acceso. Evitar
mezclar datos personales de clientes con los registros públicos de
legislación.

## 37. Procesos automáticos

Los procesos programados deben ejecutarse en servidor o infraestructura
confiable, no depender de que un usuario abra una pantalla.

Como mínimo: - Recordatorios de vencimientos. - Alertas de audiencias. -
Notificaciones de tareas. - Sincronización de fuentes. - Verificación de
enlaces. - Reintentos controlados. - Detección de duplicados. -
Respaldos. - Reportes programados.

Cada proceso debe registrar hora de ejecución, resultado, cantidad de
registros procesados, errores y próximo intento.

------------------------------------------------------------------------

# PARTE X. PRUEBAS Y CRITERIOS DE ACEPTACIÓN

## 38. Pruebas funcionales

Verificar que: - Se pueda crear, editar, consultar y cerrar un
expediente según permisos. - Los clientes se vinculen correctamente. -
Las actuaciones queden en cronología. - Los documentos se almacenen y
versionen. - Las tareas y audiencias se reflejen en agenda. - Las
notificaciones se envíen sin depender de abrir la aplicación. - Los
reportes utilicen datos reales. - El portal del cliente muestre
exclusivamente información autorizada.

## 39. Pruebas de seguridad

Verificar: - Un usuario no puede consultar expedientes ajenos
manipulando una URL o identificador. - Un cliente no puede acceder a
expedientes de otro cliente. - Un asistente no puede acceder a notas
estratégicas o finanzas restringidas. - Un auditor no puede modificar
registros. - Los archivos privados no pueden ser procesados solo por
conocer su identificador. - Las rutas API aplican autorización en
servidor. - Los enlaces compartidos pueden revocarse. - Las sesiones y
credenciales están protegidas. - Las operaciones sensibles dejan
auditoría.

## 40. Pruebas de calidad jurídica

Verificar: - Cada cita normativa corresponde a un registro del corpus. -
Cada cita indica artículo y versión. - La URL abre la fuente
correspondiente. - El estado de vigencia tiene fundamento y revisión. -
Los proyectos no se muestran como normas. - Las modificaciones no
validadas no alteran el estado. - Los textos OCR fueron cotejados cuando
corresponda. - El cálculo de plazo muestra el detalle y su fuente. - Si
no hay fuente suficiente, la IA se abstiene. - La aplicación distingue
texto oficial y texto consolidado no oficial.

## 41. Criterios de aceptación del rediseño

La transformación se considera terminada solo cuando: 1. La aplicación
tenga identidad visual Navy Executive coherente. 2. Los módulos
principales funcionen y estén conectados. 3. La autenticación y los
permisos se apliquen en backend. 4. Los datos persistan correctamente.
5. Exista trazabilidad de operaciones sensibles. 6. La agenda y las
alertas funcionen realmente. 7. El repositorio documental sea privado y
versionado. 8. La capa jurídica utilice fuentes identificadas y
metadatos. 9. La IA no invente citas ni estados de vigencia. 10. La
aplicación sea responsive y accesible. 11. Se hayan ejecutado pruebas y
documentado pendientes. 12. Exista respaldo y procedimiento de
recuperación.

------------------------------------------------------------------------

# PARTE XI. INSTRUCCIÓN FINAL DE EJECUCIÓN PARA AI STUDIO

Ahora ejecutá la transformación de la aplicación existente siguiendo
este documento como especificación funcional y técnica principal.

## Orden concreto de trabajo

**Primero:** inspeccioná el proyecto actual y elaborá internamente un
inventario de componentes, páginas, servicios, base de datos y funciones
que deben conservarse, adaptarse o sustituirse.

**Segundo:** implementá el sistema visual Navy Executive y la navegación
completa, manteniendo el funcionamiento de los componentes existentes
que sean compatibles.

**Tercero:** implementá autenticación, organizaciones, roles, permisos y
auditoría antes de habilitar datos reales de clientes o expedientes.

**Cuarto:** desarrollá los módulos de clientes, expedientes,
actuaciones, agenda, tareas y documentos con persistencia real.

**Quinto:** implementá notificaciones y procesos programados en
servidor.

**Sexto:** incorporá reportes, portal de clientes, colaboración y
automatizaciones.

**Séptimo:** incorporá el repositorio jurídico paraguayo, conectores
oficiales, metadatos, versionado y flujo de validación humana.

**Octavo:** conectá la IA mediante RAG al corpus jurídico y documental,
respetando permisos de cada usuario y expediente.

**Noveno:** ejecutá pruebas funcionales, de seguridad, privacidad,
rendimiento y exactitud jurídica.

**Décimo:** entregá un resumen de lo implementado, archivos modificados,
estructura de datos, integraciones activas, integraciones pendientes,
pruebas realizadas y riesgos no resueltos.

## Prohibiciones expresas

-   No crear botones decorativos sin acción.
-   No dejar formularios que no guarden datos.
-   No usar datos ficticios como si fueran registros reales.
-   No simular notificaciones, firmas, integraciones o cálculos.
-   No exponer expedientes, documentos o datos personales.
-   No confiar la autorización exclusivamente al frontend.
-   No sobrescribir versiones documentales o normativas.
-   No declarar vigencia ni derogación por inferencia automática.
-   No inventar artículos, fallos, resoluciones ni fuentes.
-   No eliminar funciones o datos existentes sin respaldo y plan de
    migración.
-   No reconstruir innecesariamente desde cero.
-   No considerar terminada una etapa si solo se creó su apariencia
    visual.

**Prioridad absoluta:** seguridad de la información, funcionamiento
real, trazabilidad, exactitud jurídica y experiencia profesional.

**Resultado final:** NAVY EXECUTIVE debe operar como el centro de mando
de un estudio jurídico paraguayo, con capacidad de gestionar
expedientes, clientes, documentos, plazos, equipos, finanzas y
conocimiento jurídico desde una plataforma corporativa, segura,
escalable y preparada para incorporar inteligencia artificial.

------------------------------------------------------------------------

# ANEXO --- FUENTES Y RESERVAS DEL DOCUMENTO BASE

La clasificación, enlaces y método de actualización de esta
especificación se basan en el documento aportado: *LexIAPY. Fuentes,
actualización y metadatos. Informe técnico-jurídico, borrador para
revisión profesional, diciembre de 2026*, especialmente:

-   Páginas 1 a 4: alcance, marco normativo y reservas de verificación.
-   Páginas 5 a 9: hallazgos de seguridad, estrategia de fuentes,
    actualización, IA, cumplimiento y hoja de ruta.
-   Páginas 10 a 13: directorio de fuentes oficiales, institucionales,
    legislativas, regulatorias, universitarias y privadas.
-   Páginas 14 a 16: esquema de metadatos jurídicos, privacidad,
    revisión editorial y compuerta de publicación.

El informe advierte expresamente que ciertos enlaces no fueron abiertos,
algunos portales presentaron fallos y la API del Congreso no fue
probada. Por ello, esta especificación no afirma que todos los
conectores estén operativos ni que todos los textos estén actualmente
vigentes.

**Regla de uso:** antes de activar una fuente, comprobar que el enlace
responde, que corresponde al organismo indicado y que contiene el
documento buscado. Antes de publicar una norma como vigente o utilizarla
en un escrito, verificar su publicación, modificaciones, derogaciones,
vigencia y texto aplicable.

**Fin del documento maestro.**
