# VeterinariaApp

Aplicación Android para la actividad formativa de la Semana 5 de Desarrollo APP Móviles I (PMY2201). Permite registrar dueños, mascotas, consultas, productos y pedidos. La pantalla inicial muestra el total de clientes, el total de pedidos y el último cliente registrado.

## Módulos

- `:app` contiene las pantallas de Jetpack Compose, el estado que expone el ViewModel mediante LiveData y el almacenamiento local con Coroutines.
- `:datos` contiene los modelos de clínica y ventas, las reglas de registro y el cálculo de los pedidos.
- `:utilidades` contiene validaciones reutilizables y el formato de pesos chilenos.

## Ejecución

1. Abre esta carpeta en Android Studio, con el SDK de Android 37 y el JDK integrado del IDE.
2. Sincroniza Gradle y ejecuta la configuración `app` en un dispositivo o emulador con Android 7.0 (API 24) o posterior.
3. En Clínica, registra un dueño, una mascota y una consulta. En Ventas, registra un producto y un pedido. Vuelve a Inicio y comprueba que el resumen refleje los cambios.

Para compilar y ejecutar el análisis estático desde la raíz del proyecto, con el SDK configurado:

```sh
./gradlew :app:assembleDebug :app:lintDebug
```

Los registros se guardan en el dispositivo. Cada pedido admite un producto y su cantidad.
