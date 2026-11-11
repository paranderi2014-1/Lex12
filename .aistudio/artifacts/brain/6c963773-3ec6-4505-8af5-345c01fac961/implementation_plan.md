# Plan de Implementación: Vigilancia CSJ con Gemini SDK y Base de Datos Room para Historial de Cálculos

Implementación de un componente avanzado de **Vigilancia CSJ** para la consulta de expedientes judiciales con búsqueda en lenguaje natural y análisis de estado procesal impulsado por el SDK de Gemini, junto con un módulo integral de **Historial de Cálculos en Room** para guardar, filtrar y reabrir cálculos de honorarios profesionales (Ley 1376/88) y liquidaciones laborales (Ley 213/93).

---

## 1. Decisiones y Respuestas del Usuario
- **Vigilancia CSJ:** Búsqueda en lenguaje natural con análisis de estado procesal apoyado por el SDK de Gemini (`gemini-3.8-flash`), integrando fallback normativo local para disponibilidad offline.
- **Datos de Expedientes:** Estructura completa con número de expediente, carátula, juzgado/secretaría, estado procesal, última resolución y fecha.
- **Historial de Cálculos en Room:** Pantalla dedicada con pestañas ("Todos", "Honorarios Ley 1376/88", "Liquidación Laboral Ley 213/93"), visualización de desgloses y botón directo para reabrir y editar el cálculo en la calculadora correspondiente.

---

## 2. Arquitectura de Componentes

```
┌────────────────────────────────────────────────────────────────────────┐
│                   MainActivity (Azul Marino & Plata)                   │
└───────────────┬────────────────────────────────────────┬───────────────┘
                │                                        │
        ┌───────▼──────────────┐                 ┌───────▼──────────────┐
        │  VigilanciaCsjScreen │                 │CalculationHistory    │
        │  (Búsqueda Gemini +  │                 │Screen (Pestañas      │
        │  Filtros Procesales) │                 │ + Reabrir Cálculo)   │
        └───────┬──────────────┘                 └───────┬──────────────┘
                │                                        │
        ┌───────▼──────────────┐                 ┌───────▼──────────────┐
        │CsjSurveillanceEngine │                 │CalculationDao / Room │
        │(Gemini 3.8 + Offline)│                 │(AppDatabase Local)   │
        └──────────────────────┘                 └──────────────────────┘
```

---

## 3. Plan de Cambios y Archivos

### A. Base de Datos Local Room (`AppDatabase`, DAOs y Entidades)
1. **Actualizar `SavedCalculationEntity.kt` / `CalculationDao.kt`**:
   - Ampliar campos de cálculo: tipo (`HONORARIOS_LEY_1376`, `LIQUIDACION_LEY_213`), materia, instancia, salario, antigüedad, causales, montos brutos y desgloses.
   - Métodos en `CalculationDao`:
     - `getAllCalculations(): Flow<List<SavedCalculationEntity>>`
     - `getCalculationsByType(type: String): Flow<List<SavedCalculationEntity>>`
     - `deleteCalculationById(id: Long)`
     - `insertCalculation(entity: SavedCalculationEntity): Long`
2. **Integrar guardado en `LaborCalculatorScreen`**:
   - Permitir guardar liquidaciones laborales calculadas directamente en Room para que aparezcan en el historial.

### B. Módulo de Vigilancia CSJ (`CsjSurveillanceEngine` y `VigilanciaCsjScreen`)
1. **Modelo `CsjExpediente`**:
   - `id`, `numeroExpediente` (ej. "145/2025"), `caratula`, `juzgado` (ej. "Juzgado de 1ra Instancia en lo Civil y Comercial del 3er Turno"), `secretaria`, `fuero` (Civil, Laboral, Niñez, Penal), `estadoProcesal`, `ultimaResolucion`, `fechaResolucion`, `diasParaPlazo`, `resumenIa`.
2. **Motor `CsjSurveillanceEngine`**:
   - Catálogo base representativo de causas del Poder Judicial de Asunción y principales circunscripciones.
   - Integración con `Firebase.ai.generativeModel("gemini-3.8-flash")` para responder consultas en lenguaje natural (ej. "muéstrame los juicios ejecutivos con plazo para oponer excepciones") analizando el estado procesal y sugiriendo la acción procesal inmediata según el C.P.C. paraguayo.
   - Fallback algorítmico local para cuando no haya red o clave API.
3. **UI `VigilanciaCsjScreen`**:
   - Campo de búsqueda inteligente con badge de Gemini.
   - Chips de filtro por Fuero (Todos, Civil y Comercial, Laboral, etc.) y Estado Procesal.
   - Tarjetas con estética Azul Marino y Plata Cromada con indicador de urgencia de plazo.
   - Diálogo / Panel expandible con el "Dictamen del Estado Procesal por IA".
   - Botón directo para verificar la causa en el portal de la CSJ (`https://www.csj.gov.py/`).

### C. Pantalla de Historial de Cálculos (`CalculationHistoryScreen`)
1. **UI `CalculationHistoryScreen`**:
   - Barra superior con contador de cálculos guardados y botón para limpiar historial.
   - `TabRow` con 3 pestañas: "Todos", "Honorarios (Ley 1376/88)", "Liquidaciones (Ley 213/93)".
   - Tarjeta de cálculo con fecha formateada, cliente/carátula, monto en Gs., detalle de rubros.
   - Botón **"Reabrir en Calculadora"**: transfiere los datos a `CalculatorViewModel` o al calculador laboral y navega automáticamente a la pantalla de edición.
   - Botón de compartir / copiar resumen legal y botón de eliminación individual.

### D. Navegación e Integración
1. **`HomeScreenGrid.kt`**:
   - Vincular la tarjeta de *Vigilancia de Causas CSJ* a `VigilanciaCsjScreen`.
   - Agregar acceso directo al *Historial de Cálculos* en la cabecera / TopAppBar y dentro de las calculadoras.
2. **`MainActivity.kt`**:
   - Integrar los nuevos destinos en la navegación con soporte de `BackHandler`.

---

## 4. Estado de Ejecución y Verificación

- [x] **Componente de Vigilancia CSJ (`VigilanciaCsjScreen.kt` & `CsjSurveillanceEngine.kt`)**:
  - Modelo `CsjExpediente` con número, carátula, juzgado/secretaría, fuero, estado procesal, última resolución y alertas de plazos procesales.
  - Lista filtrable por Fuero (Civil y Comercial, Laboral, Penal, Niñez) y Estado Procesal con buscador rápido.
  - Motor de búsqueda e interpretación con Gemini SDK (`gemini-3.8-flash`) para análisis procesal según el C.P.C. y C.T., con fallback local para modo offline.
  - Acceso directo al portal oficial de la CSJ y del Poder Judicial (`https://www.csj.gov.py/`).
- [x] **Base de Datos Local Room para Historial de Cálculos (`AppDatabase.kt`, `SavedCalculationEntity.kt`, `CalculationDao.kt`)**:
  - Entidad `SavedCalculationEntity` ampliada con metadatos completos: tipo de cálculo (`HONORARIOS_LEY_1376` o `LIQUIDACION_LEY_213`), cliente/trabajador, expediente, materia/causal, montos base y totales, desgloses y fundamentos normativos.
  - Métodos DAO con queries por tipo, orden cronológico inverso, inserción y borrado.
  - Guardado persistente integrado tanto en la Calculadora de Honorarios (Ley 1376/88) como en la Liquidación Laboral (Ley 213/93).
- [x] **Pantalla de Historial de Cálculos (`CalculationHistoryScreen.kt`)**:
  - Pestañas interactivas: "Todos", "Honorarios (Ley 1376/88)" y "Liquidación Laboral (Ley 213/93)".
  - Tarjetas de cálculo detalladas con montos en Guaraníes, fecha/hora formateada y citas legales.
  - Botón **"Reabrir en Calculadora"** que carga los parámetros guardados de vuelta en la calculadora para continuar editando.
  - Opciones para copiar resumen legal al portapapeles y eliminar registros.
- [x] **Integración de Navegación y Accesos Directos**:
  - Tarjeta de *Vigilancia de Causas CSJ* en `HomeScreenGrid` abre directamente `VigilanciaCsjScreen`.
  - Botón de Historial de Cálculos en el TopAppBar (`LexTopBar`) y chip de acceso rápido en la pantalla principal.
  - Intercepción fluida de `BackHandler` para volver a la pantalla de inicio.
- [x] **Pruebas y Verificación de Compilación**:
  - `compile_applet` ejecutado exitosamente.
  - Suite completa de 12 pruebas unitarias (`gradle :app:testDebugUnitTest`) ejecutadas con 100% de éxito.
