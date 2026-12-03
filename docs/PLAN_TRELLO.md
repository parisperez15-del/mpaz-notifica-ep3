# Plan de trabajo (Trello) — MPAZ Notifica EP4/EP5

Tablero sugerido: **MPAZ Notifica – DSY1105-007V**, con columnas **Por hacer · En curso · En revisión · Finalizado**.
Una tarjeta por tarea, con su responsable, fecha y checklist. Una rama de Git por tarjeta (por ejemplo `feature/E3-1-cliente-http`).

| # | Tarjeta | Responsable | Rama | Checklist |
|---|---|---|---|---|
| 1 | Análisis de la Base Entrega 3 y rúbrica EP3 | Paris + Benjamín | — | Leer rúbrica · Leer README base · Listar TODO(E3) |
| 2 | E3-1 Cliente HTTP (OkHttp + Retrofit) | Paris | feature/E3-1-cliente-http | Interceptor token · Timeouts · api() y mensajeria() |
| 3 | E3-2/E3-3 Manejo de errores | Benjamín | feature/E3-2-errores | llamar() · desdeExcepcion() · tabla de códigos HTTP |
| 4 | E3-4 Mapeadores DTO ↔ modelo | Benjamín | feature/E3-4-mapeadores | Usuario · Apoderado · Comunicación · Envío · NuevaComunicacionDto |
| 5 | E3-5 Fuente remota | Paris | feature/E3-5-fuente-remota | login · logout · referencia · bitácora · crear · canal |
| 6 | E3-6/E3-7/E3-8 Repositorio modo servidor | Paris | feature/E3-6-repositorio | sincronizar · registrarEnvioRemoto · actualizarCanalRemoto · sesión |
| 7 | E3-9 Dirección del servidor | Benjamín | feature/E3-9-servidor | validar URL · urlBase/guardar/restaurar · probarConexion |
| 8 | Microservicio ms-mensajeria | Benjamín | feature/ms-mensajeria | Controller · DespachoService · pruebas |
| 9 | Microservicio ms-comunicaciones | Paris | feature/ms-comunicaciones | Entidades JPA · Repositorios · Servicios · Controladores · Auth · Datos iniciales |
| 10 | API externa (feriados) con Retrofit | Benjamín | feature/api-externa | FeriadosApi · FuenteFeriados · tarjeta en Panel |
| 11 | Pruebas unitarias app (≥ 80 %) | Paris + Benjamín | feature/pruebas | CapaRemotaTest · MapeadoresYServidorTest · RepositorioRemotoTest · FeriadosTest · LoginUiTest |
| 12 | Pruebas de los microservicios | Benjamín | feature/pruebas-backend | MockMvc ms-comunicaciones · DespachoServiceTest |
| 13 | APK firmado (.jks) | Paris | feature/firma | keystore · keystore.properties · assembleRelease · apksigner verify · captura |
| 14 | README y documentación técnica | Paris | feature/readme | Integrantes · funcionalidades · endpoints · pasos · capturas |
| 15 | Prueba completa y entrega AVA | Paris + Benjamín | — | Compila desde cero · ZIP sin build/ · subir AVA grupal · activar enlace individual |
| 16 | Preparación defensa EP5 | Paris + Benjamín | — | Ensayo 15 min · modificación en vivo · explicar pruebas y firma |

Evidencia para la entrega: captura del tablero con las tarjetas asignadas y movidas a **Finalizado**.
