\# LocalKits



Aplicación Android para encontrar lugares para comer o ventas de estudiantes cerca de UPAEP, con la distancia y ruta de google maps.



\*\*Integrantes:\*\* David de la Vega Alonso y Enrique Joel Martínez Ruvalcaba

\*\*Carrera:\*\* Ingeniería en Computación y Sistemas



\## Objetivo



Ayudar a los estudiantes a decidir dónde comer sin salir a buscar. La app reúne en un solo lugar restaurantes, cafés y emprendimientos de estudiantes, con su descripción, horario y distancia desde donde está el usuario.



\## Funciones



\- Categorías: comida corrida y a la carta, comida rápida, comida extranjera, ventas y emprendimientos, cafés y otros.

\- Lista de lugares por categoría, con nombre, descripción, horario y distancia (en metros o kilómetros).

\- Botón "Cómo llegar" para ver el lugar en google maps.

\- Agregar, editar y eliminar lugares desde la app.

\- Los datos se guardan en el teléfono y siguen ahí al cerrar la app.

\- Solicitud de permiso de ubicación y aviso cuando falta el permiso o el GPS está apagado.



\## Tecnologías



\- Android, Java, Android Studio

\- SQLite para el almacenamiento local

\- LocationManager y LocationManagerCompat para la ubicación

\- Intents explícitos entre pantallas y a Google Maps

\- ActivityResultLauncher para permisos y para el formulario

\- Material Components (botones y tarjetas)



\## Estructura del proyecto



\- `Kitsplash`: pantalla de splash con barra de carga.

\- `Kitsmenu`: categorías.

\- `Kitslista`: lista de lugares de cada categoría mostrando la distancia de la ubicación del usuario.

\- `Kitsagregar`: formulario para agregar o editar un lugar.

\- `Lugar`: modelo de datos de un lugar.

\- `LugarAdapter`: adaptador de la lista y botón de Maps.

\- `DatabaseHelper`: creación de la base de datos y consultas.



\## Cómo ejecutarlo



1\. Clona el repositorio y ábrelo con Android Studio.

2\. Espera a que termine la sincronización de Gradle.

3\. Conecta un celular Android con depuración USB activada (el cable debe tener la función de transferencia de datos), o crea un emulador.

4\. Presiona Run para instalarla (una vez instalada puede ser abierta cuando sea pero para actualizarla hay que repetir el proceso).

5\. Al abrir la app, acepta el permiso de ubicación.



\## Permisos



La app calcula localmente la distancia, más no envía datos a ningún servidor

\## en la carpeta de Docs se encuentra la documentación, el prototipo y el modelo de la base de datos





