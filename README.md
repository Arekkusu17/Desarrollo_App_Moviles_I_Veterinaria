# VeterinariaApp

Aplicación Android para gestionar dueños, mascotas y consultas de una veterinaria, además de sus productos y pedidos. La pantalla de **Inicio** muestra el total de clientes, el total de pedidos y el último cliente registrado. Los datos se guardan en el dispositivo.

Proyecto de la Semana 6 de Desarrollo APP Móviles I (PMY2201), actividad «Avanzando hacia Android Studio».

## Ejecutar en Android Studio

1. Abre la carpeta `VeterinariaApp` con **File → Open**. El proyecto usa el SDK **Android 37.0** y el JDK integrado de Android Studio.
2. Espera a que termine la sincronización de Gradle y selecciona la configuración **`app`**.
3. Elige un emulador o un dispositivo con Android 7.0 (API 24) o posterior y pulsa **Run**.

Desde la raíz del proyecto también puedes compilar y ejecutar lint:

```sh
./gradlew :app:assembleDebug :app:lintDebug
```

## Cómo probar la app

- **Animaciones.** Abre la app para ver el Fade In de Inicio. Pulsa **Ver productos y pedidos** para ver el Fade Out de Inicio y el Fade In de Ventas.
- **Menú interactivo.** Abre el menú de tres puntos y selecciona **Clientes**, **Productos** o **Pedidos**. Cada opción abre su listado.
- **Indicador de progreso.** Pulsa **Actualizar datos** en el menú. Durante la lectura aparece el mensaje «Cargando datos de la veterinaria…». Con pocos registros, el indicador puede durar solo un instante.
- **Integración.** Registra un cliente y un producto, crea un pedido y vuelve a **Inicio** para comprobar que el resumen se actualizó. Cierra y vuelve a abrir la app para confirmar que los datos se guardaron.
- **Pruebas.** Consulta [Pruebas realizadas](#pruebas-realizadas) para ver los resultados de los dos emuladores.
- **Entrega.** El ZIP incluye el proyecto, este README y las siete capturas de la carpeta `evidencias/`.

## Pruebas realizadas

Se usaron datos ficticios y dos emuladores con Android 37.0.

| Prueba | Resultado observado |
| --- | --- |
| Pantalla de 1080 × 2400 px | Se verificaron los fundidos, los tres accesos del menú, el regreso a Inicio y el registro de un cliente, un producto y un pedido. El resumen conservó los cambios al volver a abrir la app. |
| Pantalla de 720 × 1280 px | Se verificaron el menú y la navegación a Pedidos. El botón **Agregar pedido** quedó deshabilitado cuando faltaban los registros previos. |
| Carga y recuperación | Con un archivo válido de prueba de 36 MiB, el indicador se vio durante la lectura y desapareció al mostrar el resumen. Con un archivo inválido, apareció el mensaje de error. Al restaurar el archivo válido y pulsar **Reintentar**, volvieron a mostrarse los datos. |
| Compilación y análisis estático | `assembleDebug` y `lintDebug` finalizaron correctamente. Lint registró **0 errores y 5 advertencias** relacionadas con las dependencias y el manifiesto. |

También se repitió **Actualizar datos** con un registro pequeño. En la grabación se alcanzó a ver el indicador antes de que reapareciera el resumen con tres clientes y un pedido.

## Módulos

| Módulo | Responsabilidad |
| --- | --- |
| `:app` | Interfaz en Jetpack Compose, estado expuesto mediante LiveData y lectura y escritura local con corrutinas. |
| `:datos` | Modelos de clínica y ventas, reglas de registro y cálculo del total de pedidos. |
| `:utilidades` | Validaciones reutilizables y formato de pesos chilenos. |

## Capturas

### Animaciones

**Fade In al iniciar la aplicación**

<img src="evidencias/01_fade_in_arranque.png" alt="Resumen de atención apareciendo al abrir VeterinariaApp" width="220">

**Cambio de Inicio a Ventas**. El primer fotograma muestra la salida de Inicio y el segundo, la entrada de Ventas.

<img src="evidencias/01a_fade_out_inicio.png" alt="Fade Out del resumen de Inicio" width="220">
<img src="evidencias/01b_fade_in_ventas.png" alt="Fade In de los listados de Productos y Pedidos" width="220">

### Menú y progreso

El menú muestra los accesos a los listados y la acción **Actualizar datos**. La segunda captura muestra el indicador circular durante la lectura del registro.

<img src="evidencias/02_menu_desplegable.png" alt="Menú con Clientes, Productos, Pedidos y Actualizar datos" width="220">
<img src="evidencias/03_indicador_de_carga.png" alt="Indicador circular con el mensaje Cargando datos de la veterinaria" width="220">

### Pedidos

La primera captura muestra un pedido guardado. La segunda muestra el estado inicial en la pantalla compacta, con **Agregar pedido** deshabilitado hasta que existan un cliente y un producto registrados.

<img src="evidencias/04_listado_pedidos.png" alt="Listado con un pedido guardado de prueba" width="220">
<img src="evidencias/05_pedidos_pantalla_compacta.png" alt="Pedidos en pantalla compacta con el botón Agregar pedido deshabilitado" width="220">
