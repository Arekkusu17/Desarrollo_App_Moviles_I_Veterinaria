# VeterinariaApp

Aplicación Android para la actividad «Avanzando hacia Android Studio» de la Semana 6 de Desarrollo APP Móviles I (PMY2201). Permite registrar dueños, mascotas, consultas, productos y pedidos. La pantalla inicial muestra el total de clientes, el total de pedidos y el último cliente registrado.

## Interfaz de la Semana 6

- El contenido de inicio aparece con un fundido de entrada. Al cambiar de pantalla, el contenido anterior se desvanece y aparece el nuevo.
- El menú de tres puntos da acceso a los listados de clientes, productos y pedidos. Cada listado reutiliza el formulario de registro correspondiente.
- La opción «Actualizar datos» vuelve a leer el registro local. Mientras se completa la lectura, la app muestra un indicador circular con el mensaje «Cargando datos de la veterinaria…». Si falla, permite reintentar.

## Módulos

- `:app` contiene las pantallas de Jetpack Compose, el estado que expone el ViewModel mediante LiveData y el almacenamiento local con Coroutines.
- `:datos` contiene los modelos de clínica y ventas, las reglas de registro y el cálculo de los pedidos.
- `:utilidades` contiene validaciones reutilizables y el formato de pesos chilenos.

## Ejecución

1. Abre esta carpeta en Android Studio, con el SDK de Android 37 y el JDK integrado del IDE.
2. Sincroniza Gradle y ejecuta la configuración `app` en un dispositivo o emulador con Android 7.0 (API 24) o posterior.
3. Abre el menú de tres puntos y selecciona Clientes, Productos o Pedidos. Registra un cliente y un producto antes de crear un pedido.
4. Vuelve a Inicio, comprueba el resumen y selecciona «Actualizar datos» para recargar el registro.

Para compilar y ejecutar el análisis estático desde la raíz del proyecto, con el SDK configurado:

```sh
./gradlew :app:assembleDebug :app:lintDebug
```

Los registros se guardan en el dispositivo. Cada pedido admite un producto y su cantidad.

## Validación

| Prueba | Resultado |
| --- | --- |
| Navegación | Se verificaron los accesos a Clientes, Productos y Pedidos, y el regreso a Inicio con el botón Atrás de Android. |
| Animaciones | Se verificaron el fundido de entrada del contenido y los fundidos al navegar entre Inicio y Ventas. |
| Carga y reintento | El indicador apareció durante la lectura de un archivo de prueba válido de 36 MiB y desapareció al cargar el resumen. Con un archivo inválido apareció el mensaje de error. Al restaurar el archivo y pulsar «Reintentar», volvieron a mostrarse los datos. |
| Registro y persistencia | Se guardó un cliente, un producto y un pedido. El resumen y el último cliente se conservaron al cerrar y volver a abrir la app. |
| Pantalla compacta | Se verificaron el menú, la navegación a Pedidos y el estado inicial con «Agregar pedido» deshabilitado hasta registrar un cliente y un producto. |
| Compilación y lint | `assembleDebug` y `lintDebug` terminaron correctamente. Lint reportó 0 errores y 5 advertencias de dependencias y manifiesto. |

Las pruebas se ejecutaron en dos dispositivos virtuales Android 37.0 con pantallas de 1080×2400 y 720×1280 píxeles. Se usaron datos ficticios.

## Capturas

- [Fade In al arrancar la aplicación](evidencias/01_fade_in_arranque.png).
- [Fade Out de Inicio](evidencias/01a_fade_out_inicio.png) y [Fade In de Ventas](evidencias/01b_fade_in_ventas.png), fotogramas de la misma transición.
- [Menú desplegable](evidencias/02_menu_desplegable.png) con los accesos y la acción de actualizar.
- [Indicador de carga](evidencias/03_indicador_de_carga.png) durante la lectura del registro.
- [Pedido guardado](evidencias/04_listado_pedidos.png) y [estado inicial de Pedidos en pantalla compacta](evidencias/05_pedidos_pantalla_compacta.png).
