# Prueba cerrada de PeruTours en Google Play

| Campo de la ficha | Valor para la primera versión |
| --- | --- |
| Nombre | PeruTours |
| Identificador de Android | `pe.perutours.smarttravel` |
| Idioma principal | Español (Latinoamérica) |
| Categoría | Viajes y guías |
| Descarga | Gratuita |
| Correo de contacto | msanchezosorio88@gmail.com |
| Descripción breve | Explora el Perú, cotiza tu viaje y organiza tu reserva. |
| Política de privacidad | https://peru-tours-bc8f8.web.app/privacidad/ |
| Solicitud de eliminación de cuenta | https://peru-tours-bc8f8.web.app/eliminar-cuenta/ |

Descripción para la ficha

> Explora destinos y paquetes en el Perú. Elige las actividades que te interesan,
> envía una solicitud de viaje y revisa la propuesta de la agencia. Cuando aceptes
> la cotización, podrás registrar tu comprobante y consultar el estado de tu
> reserva. Guarda tus destinos favoritos y consulta tu itinerario y recordatorios
> desde la aplicación.

## Preparar el archivo para Play

La variante `release` usa API 36 y el identificador `pe.perutours.smarttravel`.
La variante de desarrollo conserva `com.example.perutours`. Las dos están asociadas
al mismo proyecto Firebase. Una primera instalación de la variante de Play crea su
propia base local. Los perfiles, cotizaciones y reservas en Firebase siguen
disponibles al iniciar sesión con la misma cuenta.
Los favoritos de Room y los comprobantes pendientes permanecen en el dispositivo
en que se guardaron. La migración de Android entre equipos excluye estos datos.

Genera el paquete en Android Studio mediante **Build → Generate Signed Bundle / APK
→ Android App Bundle**. Selecciona `release` y firma con la clave de subida del
equipo. Guarda la clave y su respaldo fuera de Git. En una actualización usa la
misma clave y un `versionCode` mayor que el último que se haya cargado en Play.

La versión `release` usa Firebase AI Logic sin empaquetar la clave REST privada
de Gemini. El servicio todavía está deshabilitado en el proyecto. Mientras tanto,
el asistente y las recomendaciones muestran su respuesta de respaldo.

Para habilitar Gemini en la versión de prueba, abre **Firebase AI Logic → Empezar**
y selecciona **Gemini Developer API**. Revisa la cuota y el costo del proyecto.
Después de crear la ficha, vincula `peru-tours-bc8f8` en **Play Console → Integridad
de la app → Play Integrity API**. En **Firebase → App Check**, registra
`pe.perutours.smarttravel` con Play Integrity y la huella SHA-256 del certificado
de **firma de la app** que muestra Play Console. Instala la app desde el enlace
de la prueba cerrada y verifica una respuesta del asistente que use IA.

[Configurar Firebase AI Logic](https://firebase.google.com/docs/ai-logic/get-started?api=dev) ·
[Configurar App Check con Play Integrity](https://firebase.google.com/docs/app-check/android/play-integrity-provider)

Geoapify sigue utilizando la clave configurada en `local.properties`.
Para una distribución prolongada utiliza una clave de Geoapify dedicada a la app
con cuota y restricciones adecuadas, o traslada las consultas a un servicio del equipo.

## Publicar los enlaces de soporte

Los dos enlaces se sirven desde el directorio `play-support`. Una vez que el
equipo apruebe el texto y designe a quien atiende las solicitudes, publica el
contenido desde la carpeta del proyecto.

```powershell
npx -y firebase-tools@latest deploy --only hosting --project peru-tours-bc8f8
```

Comprueba que ambas URL abran sin iniciar sesión. La eliminación se solicita
por correo desde el perfil o la página web y la atiende el equipo.

Para atender una solicitud, confirma la titularidad antes de actuar, identifica
el UID y revisa los datos asociados en Authentication, Firestore y Storage.
Además del perfil y sus subcolecciones, revisa solicitudes, propuestas y sus
subcolecciones, reservas, pagos y archivos de comprobantes, itinerarios,
checklists e incidencias. Elimina los datos que proceda borrar y confirma el
resultado al titular. Documenta cualquier retención aplicable y su motivo.

## Habilitar los avisos de incidencias

Firebase tiene desplegadas las funciones de cotizaciones y revisión de pagos.
Los dos avisos de incidencias se pueden desplegar por separado en la misma región.
Ejecuta el comando desde la carpeta del proyecto cuando el equipo autorice ese despliegue.

```powershell
npx -y firebase-tools@latest deploy --only 'functions:notificarNuevaIncidencia,functions:notificarRespuestaIncidencia' --project peru-tours-bc8f8
```

Prueba con una incidencia simulada. El agente recibe el aviso al crearse la
incidencia y el cliente recibe otro cuando el agente responde o cambia su estado.

## Completar Play Console

1. Crea la ficha con el identificador de publicación y agrega el ícono, la
   imagen destacada y las capturas. Usa capturas con datos ficticios.
2. Declara los usos reales de datos en **Contenido de la app**. Revisa cuenta y
   perfil, ubicación, fotos y comprobantes, datos de viajes, mensajes del
   asistente, datos de uso y los SDK habilitados. La política describe los usos
   observados. El equipo debe confirmar las respuestas de Seguridad de los datos.
3. En **Acceso a la app** proporciona credenciales vigentes de cuentas de
   demostración con correo verificado e instrucciones para llegar a las
   funciones de los roles. Completa sus perfiles con un teléfono válido para
   probar las notificaciones. Firestore rechaza el registro del token de aviso
   si el perfil antiguo tiene el teléfono vacío. Utiliza un expediente simulado.
   Para probar el proceso de pago, usa un comprobante de prueba y describe el
   procedimiento sin pedir una transferencia real al revisor.
4. En **Pruebas cerradas**, añade los correos de los testers, carga el AAB firmado
   y envía la versión desde **Descripción general de la publicación**. Cuando
   quede activa, comprueba que un tester pueda instalar con el enlace.

[Revisión de Google Play](https://support.google.com/googleplay/android-developer/answer/9859455?hl=es-419) ·
[Eliminación de cuenta](https://support.google.com/googleplay/android-developer/answer/13327111?hl=es-419) ·
[Prueba cerrada](https://support.google.com/googleplay/android-developer/answer/9845334?hl=es-419)
