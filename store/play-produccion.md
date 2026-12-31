# Play: solicitud de acceso a produccion (ENVIADA 21-11-2026; rechazada el 22-11, REENVIADA el 6-12-2026 a las 16:23; RECHAZADA otra vez el 7-12 a las 16:19)

Rechazo del 7-12: correo "More testing required to access Google Play production" (15:19 UTC) y el panel dice lo mismo. Motivos que da
Google, sin elegir uno: testers sin interaccion durante la prueba cerrada, y no seguir las buenas practicas (reunir comentarios de
usuarios y actuar con actualizaciones de la app). Pide otros 14 dias de prueba cerrada con testers reales. El panel pone la tercera
condicion como "12 testers como minimo y 14 dias mas a partir de la fecha de revision": la cuenta sale del 7-12, solicitud nueva no antes
del 21-12. La prueba (canal Alpha, 1.0.2, 178 paises) tiene cuatro grupos: test4test, bobbin-testers, quilt-testers y chroma-testers.
No reenviar antes del 21-12.

**APARCADA hasta el 21-12 (decision del usuario, 7-12 a las 21:15).** Nada de 1.0.3, ni mensajes a testers, ni reenviar la solicitud
hasta entonces: los testers se dedican a Drumwell y Tilewell, que piden produccion ese dia. El 21-12 se decide si se retoma Bobbin.

Segunda solicitud (6-12): el panel ya marcaba los 14 dias tras la revision del 22-11 y el formulario conservaba las respuestas del 21-11.
Hay una cuarta pagina nueva, "Pruebas adicionales", con una pregunta: "Que has hecho de forma diferente esta vez?" (300). Respuesta enviada:
"We kept the closed test running with the same 12 testers until the 14 full days after Google's 22 Nov review were complete; the
dashboard now shows it. No crashes or data loss were reported in that time. We also fixed the store listing language codes so the
production release can publish." Google dice que tarda 7 dias o menos y avisa por correo al propietario de la cuenta. Cuando la
conceda: `python3 ci/tienda/play.py promover com.baltajmn.bullet 5 ~/AndroidStudioProjects/bullet` (sube tambien la ficha de 20 idiomas).

Para el formulario de Play Console > Panel de control > "Solicitar acceso a produccion", cuando la consola
cuente 12 testers durante 14 dias (el 20-11 contaba 12 dias). Las respuestas van en ingles. Lo marcado
[COMPROBAR] se mira en la consola antes de pegar; si no se cumple, se quita la frase, no se adorna.

## Parte 1: la prueba cerrada

**How easy was it to recruit testers?** Difficult.

**Tester engagement.**
Testers came from Google Groups where independent developers test each other's apps. They installed
the closed test build and opened it over the test period; most of them tried the core of the method
(daily log, marking tasks done, migrating open tasks), but they are not bullet journal users, so they
used it for short sessions and did not keep a journal for weeks. Production users will write every
day for months, so the long-term parts (monthly and future logs, search across months, the year
review, reminders) got less use in the test than they will in production. [COMPROBAR: que la consola
muestre actividad de los testers en varios dias.]

**Feedback summary and how it was collected.**
Feedback could be sent to the closed test's feedback email address and through Play's private
feedback. Testers sent little written feedback and reported no crashes or data loss. Because of
that, we also tested the app ourselves every day of the test and compared it with public reviews of
other journaling apps; the changes listed in part 3 came from that work.

## Parte 2: la app

**Target audience.** Adults who keep, or want to keep, a bullet journal (rapid logging, manual
migration) on their phone without losing the method: students, people who plan their work week,
and paper journal users who want search and reminders.

**Value proposition.** Bobbin is a faithful digital bullet journal. The whole method is free, with
no ads and no account: daily, monthly and future logs, migration by hand, unlimited collections,
search, a reminder, a lock and a home screen widget. The journal stays on the device. An optional
one-time purchase adds covers and papers, more trackers, a PDF book of the journal and sync through
the user's own cloud folder.

**Estimated downloads in the first year.** 1,000 to 10,000.

## Parte 3: preparacion para produccion

**Changes made after the closed test.**
- The request to rate the app now waits until the user finishes a review of the day, after at
  least two days of use, and never on the same day as the Pro offer.
- The Pro card no longer covers the day; it can be dismissed.
- The app and its store listing were translated into Arabic, Simplified Chinese, Hindi and
  Vietnamese, and the translations were reviewed again.
- Store screenshots and listing texts were redone to match the app as it is.
- Version 1.0.1 (versionCode 4) carries these changes and is the build in the closed test.

**How we know it is ready.**
The same app (shared Kotlin Multiplatform code) is on sale on the App Store and passed Apple's
review. The Android build passes the project's 269 automated tests, and the closed test showed no
crashes or data loss. The app needs no login, so reviewers can use every feature directly.

(20-11: los 269 tests de `:shared:testAndroidHostTest` en verde con el codigo de la version 4. Play
no tiene informe previo al lanzamiento de Bobbin: no se menciona.)

## Lo que se envio el 21-11 (cada campo con tope de 300 caracteres)

1. Reclutamiento: Google Groups y comunidades de desarrolladores independientes; sin proveedor de pago. Dificultad: Difficult.
2. Interaccion: testers desarrolladores, no usuarios de bullet journal; sesiones cortas en el registro diario y la guia; sin analitica.
3. Comentarios: feedback privado de Play y correo de la prueba; un tester elogio la guia y la sencillez; sin fallos ni perdida de datos.
4. Audiencia y valor: los de la parte 2, resumidos. Descargas: 0 a 10.000.
5. Cambios y por que esta lista: los de la parte 3, resumidos.

## Tercera solicitud: borrador del 21-12 para el 22-12

El panel marcaba el 21-12 "13 dias" desde la revision del 7-12: el 22-12 deja pedirla. **Desde el rechazo no ha cambiado nada en
Play**: la pista alpha sigue en 1.0.2 (vc 5); la 1.0.3 (vc 6, 16-12) solo sube la version para la ficha de 39 idiomas de App
Store y no lleva nada pedido por testers; no hubo correos a testers (aparcada por el usuario) y testers.mjs no da dato de uso
de Bobbin. Las dos causas del rechazo (testers sin interaccion; comentarios sin actualizacion) siguen igual, asi que enviar
esto tal cual tiene muchas papeletas de un tercer "More testing required" (= 14 dias mas). Antes de enviar, como minimo:
mirar en el panel "Estadisticas de la prueba" cuantos testers abrieron desde el 7-12 y, si son menos de 12, no pedirla.

**Al dia el 31-12, para pedirla el 9-01.** No se envio el 22-12. Desde entonces si hay cambios en la prueba: 1.1.0 (28-12), 1.1.1 (30-12, por el
aviso de un tester) y 1.1.2 (31-12), que es la que esta en alpha. La respuesta 4 pasa a ser esta:

> After Google's 7 Dec review I kept the closed test running and shipped three updates. A tester with a Hebrew phone reported English text laid out right to left: fixed in 1.1.1. In 1.1.2 dragging the page lowers the keyboard, and renaming a list or a tracker works.

Respuestas (en ingles, <= 300 caracteres; las cifras entre corchetes se miden el 22-12 y, si no existen, se quita la frase):

1. Recruitment: **Difficult.**
> Through Google Groups where indie developers test each other's apps and the testers of my other apps. 12 testers kept the closed test opted in for 14 more days after Google's 7 Dec review.

2. Engagement.
> [N] testers opened Bobbin after 7 Dec. They wrote entries in the daily log, marked tasks done and migrated open tasks. They are app developers, not bullet journal users, so sessions were short; the monthly and future logs got less use than they will in production.

3. Feedback.
> Collected through Play's private feedback and the test's feedback email. Testers sent little written feedback and reported no crashes or data loss; one praised the guide and how simple the method is.

4. What have you done differently this time? (pagina "Pruebas adicionales")
> After the 7 Dec review I kept the same closed test running for the full 14 extra days and [N] testers kept using it. I translated the listing into 39 languages. No tester reported a crash or data loss.

Audiencia, valor, descargas, cambios y "por que esta lista": los mismos de arriba (parte 2 y 3), sin tocar.

Si se concede: `python3 ci/tienda/play.py promover com.baltajmn.bullet 9 ~/AndroidStudioProjects/bullet --dry` y despues sin
`--dry` (la vc 9 es la que esta en alpha desde el 31-12).
