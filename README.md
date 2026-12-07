# Clínica Veterinaria

Aplicación Android para registrar dueños y mascotas, consultar servicios veterinarios y agendar atenciones. El resumen muestra los registros de la sesión y se actualiza al guardar.

## Ejecutar

En Android Studio, abre esta carpeta, selecciona Java 17 o 21 como **Gradle JDK** y espera la sincronización. Instala Android SDK Platform 35 y Build Tools 35.0.0 si el IDE los solicita. Inicia un emulador desde **Tools > Device Manager**, o conecta un teléfono con depuración USB, y ejecuta la configuración **app**.

La aplicación admite Android 5.0 (API 21) o superior. La primera compilación necesita Internet para descargar dependencias; la aplicación funciona sin conexión.

Desde la terminal, dentro de esta carpeta, también puedes generar el APK:

```bash
./gradlew :app:assembleDebug
```

En Windows utiliza `gradlew.bat :app:assembleDebug`. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Navegar por la clínica

El botón de menú de la barra superior abre **Inicio**, **Dueños**, **Mascotas**, **Servicios** y **Consultas**. Seleccionar una opción cierra el menú y abre esa sección. También puedes usar la barra inferior. Tocar fuera del menú o pulsar Atrás lo cierra.

Los cambios de pantalla tienen un desvanecimiento breve. Durante la transición se bloquean los toques para evitar acciones repetidas. Cada sección conserva su posición de desplazamiento al volver a ella.

En los formularios, **Volver** y el botón Atrás del dispositivo descartan los datos que aún no has guardado. Desde una sección principal, Atrás vuelve a Inicio.

## Inicio y resumen

Al abrir la app aparece **Cargando servicios veterinarios…** junto a un indicador circular. El catálogo es local y su carga se simula sin bloquear la interfaz. El indicador desaparece al terminar y se muestra Inicio.

El resumen presenta los dueños registrados, las consultas, el nombre del último dueño y el número de mascotas. Los valores cambian automáticamente al guardar. Cambiar el estado de una consulta mantiene el mismo número de atenciones.

**Actualizar resumen** vuelve a consultar los registros de la sesión. Durante la operación aparece una barra de progreso con **Generando resumen de la clínica…** y el botón queda temporalmente deshabilitado. Los datos siguen visibles. Si la operación falla, puedes volver a intentarlo; los registros existentes se conservan.

## Registrar dueños

Abre **Dueños**, pulsa **Registrar dueño** y completa nombre, teléfono y correo electrónico. Los tres campos son obligatorios.

El teléfono admite de 7 a 15 dígitos y un `+` opcional. Puedes usar separadores: `+56 9 1234 5678` se guarda como `+56912345678`. El correo debe ser válido, por ejemplo `ana@ejemplo.cl`.

El correo identifica al dueño sin distinguir mayúsculas. Repetir exactamente sus datos no crea otro registro. Si el correo ya pertenece a un dueño con otro nombre o teléfono, el campo muestra el conflicto.

## Registrar mascotas

Primero registra al dueño. En **Mascotas**, pulsa **Registrar mascota** y selecciona al responsable. Completa el nombre, la especie y la edad en años, entre 0 y 40. Usa 0 si aún no cumple un año. La raza es opcional.

Cada mascota queda asociada a su dueño. No se permite repetir una ficha con el mismo responsable, nombre y especie.

## Consultar servicios

**Servicios** muestra un catálogo de 15 atenciones con precios de demostración en pesos chilenos. La búsqueda filtra por nombre o descripción mientras escribes; admite mayúsculas y palabras con o sin tilde. El contador indica cuántos servicios coinciden con el texto.

Puedes probar con `consulta` para ver cuatro resultados, `laboratorio` para encontrar los dos exámenes, `imagenes` para los dos servicios de diagnóstico, o `ecografia` para ver Ecografía abdominal. Cuando no hay coincidencias aparece un aviso. Borrar el texto recupera los 15 servicios.

| Servicio | Precio final |
| --- | ---: |
| Consulta general | $18.000 |
| Vacunación | $22.000 |
| Control preventivo | $15.000 |
| Consulta dermatológica | $32.000 |
| Consulta nutricional | $28.000 |
| Consulta felina | $26.000 |
| Control geriátrico | $24.000 |
| Desparasitación interna | $12.000 |
| Desparasitación externa | $14.000 |
| Examen de sangre | $25.000 |
| Examen de orina | $18.000 |
| Ecografía abdominal | $38.000 |
| Radiografía | $35.000 |
| Limpieza dental | $45.000 |
| Corte de uñas | $8.000 |

Para contratar uno o varios servicios, registra una mascota y pulsa **Agendar consulta**. El catálogo utiliza precios predefinidos.

## Agendar consultas

Abre **Consultas** y pulsa **Agendar consulta**, o utiliza el botón de la ficha de una mascota. Elige la mascota y completa la fecha, el motivo y al menos un servicio.

Junto a la fecha, **Elegir** abre el calendario. Selecciona un día y pulsa **Confirmar**. **Cancelar** conserva la fecha anterior. También puedes escribir una fecha existente en formato `DD/MM/AAAA`.

El total se actualiza al marcar los servicios. Consulta general y Vacunación, por ejemplo, suman **$40.000**. **Registrar consulta** guarda la atención con su mascota, dueño, fecha, motivo y total.

Al guardar, los mensajes de validación aparecen debajo de cada campo que debes corregir. Los campos de texto se resaltan en rojo y el mensaje se limpia al editarlos. Los datos incompletos no se registran.

## Seguir las atenciones

**Consultas** muestra primero las atenciones registradas más recientemente.

| Estado | Acción disponible | Resultado |
| --- | --- | --- |
| Programada | Iniciar atención | Cambia a En atención. |
| En atención | Finalizar consulta | Cambia a Finalizada. |
| Finalizada | Sin acciones | La atención está completada. |

Después de registrar datos o actualizar el estado de una atención, un aviso confirma el resultado. Puedes descartarlo con **Cerrar**.

## Datos de la sesión

Los registros se mantienen en memoria durante la sesión de la aplicación. Al rotar el dispositivo se conservan los datos, el resumen y el formulario activo, incluida la selección del calendario. Las operaciones en curso continúan sin iniciarse nuevamente por la rotación.

Si Android finaliza el proceso o fuerzas el cierre, los registros se reinician. La app no utiliza un servidor ni una base de datos persistente.


## Arquitectura MVVM

`Cliente` es un dueño, `Producto` es un servicio y `Pedido` es una atención veterinaria. `Mascota` conserva la relación entre el dueño y su atención.

| Componente | Responsabilidad | Ubicación |
| --- | --- | --- |
| Model | Entidades, validación de registros, relaciones, cotizaciones y estados de atención | `datos/.../modelo` y `datos/.../datos` |
| Contratos | Operaciones observables de clientes, mascotas, productos, pedidos y resumen | `datos/.../repositorio` |
| View | Presentar estado, capturar eventos y navegar | `interfaz/.../ui` |
| MainViewModel | Estado del resumen e indicador de actualización | `interfaz/.../viewmodel/MainViewModel.kt` |
| RegistroViewModel | Borradores de formularios, errores, listados y acciones de registro | `interfaz/.../viewmodel/RegistroViewModel.kt` |
| ConsultaViewModel | Carga y búsqueda de productos/servicios | `interfaz/.../viewmodel/ConsultaViewModel.kt` |
| Composición | Crear una sesión de repositorios y suministrarla a los tres ViewModels | `app/.../MainActivity.kt` |
| Utilidades | Fechas, formato y validadores reutilizables de Kotlin | `utilidades` |

```mermaid
flowchart LR
    V[View: Composables] -->|eventos| VM[Main / Registro / Consulta ViewModel]
    VM -->|operaciones| I[Interfaces de repositorio]
    I --> R[Implementaciones locales]
    R --> M[Modelos y almacén de sesión]
    M -->|cambios de datos| VM
    VM -->|StateFlow de solo lectura| V
```

La vista no accede a los repositorios ni calcula cotizaciones. `FormularioConsulta` muestra el total que publica `RegistroViewModel`; este lo solicita a `ProductoRepositorio`. Las reglas de validez se comprueban en el Model antes de escribir y los errores se trasladan al estado de presentación. Los campos de los formularios viven en el ViewModel; el calendario conserva su estado visual local.

Los contratos pequeños permiten sustituir cada repositorio por otro local, remoto o falso. `RepositoriosLocales` es el punto de composición y comparte un `AlmacenClinica` entre los repositorios de clientes, mascotas, pedidos y resumen. El catálogo tiene su repositorio independiente. El almacén publica nuevas instantáneas y avanzar una atención crea un nuevo `Pedido`, para que el cambio llegue a los observadores.

`MainActivity` crea los ViewModels mediante `viewModel { ... }`. Las factorías reciben las mismas dependencias durante la primera creación. Ante una recreación de la Activity, Android recupera los tres ViewModels y sus repositorios anteriores; la propiedad diferida de dependencias no abre otra sesión. Los datos duran la sesión de la Activity y sus cambios de configuración. Un cierre del proceso o una nueva sesión completa comienza sin registros.

## SOLID y KISS aplicados

| Principio | Cómo se aplica |
| --- | --- |
| SRP | Repositorios por entidad y resumen; tres ViewModels de presentación con responsabilidades distintas. |
| Abierto/cerrado | Se puede aportar otra implementación de los contratos sin modificar los ViewModels. |
| Sustitución de Liskov | Las pruebas usan `ProductoRepositorio` y `ResumenRepositorio` falsos con el mismo contrato. |
| Segregación de interfaces | Cada contrato ofrece operaciones de una responsabilidad concreta. |
| Inversión de dependencias | Los ViewModels reciben interfaces por constructor; solo la raíz de composición elige implementaciones. |
| KISS | Listas locales, inyección manual y funciones directas, organizadas en módulos con responsabilidades claras. |

## Pruebas automatizadas

Desde la raíz del proyecto:

```bash
./gradlew :app:assembleDebug :datos:test :utilidades:test :interfaz:testDebugUnitTest :app:lintDebug :interfaz:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

El segundo comando requiere un AVD iniciado o un dispositivo con depuración USB.

- `RepositoriosLocalesTest`: registros, duplicados, referencias, totales, fechas, búsqueda y transiciones de atención.
- `IntegracionMvvmTest`: escrituras mediante RegistroViewModel que actualizan el resumen de MainViewModel, errores y búsqueda del catálogo.
- `CargaYRepositoriosFalsosTest`: carga, reintento, errores y sustitución de repositorios por interfaces.
- `FechaSelectorTest` y pruebas de utilidades: fechas y validaciones reutilizables.
- `ClinicaFlujoTest` y `ProgresoCargaTest`: integración con las vistas, formularios, búsqueda, navegación, animación, calendario, rotación y progreso en Android.

Los resultados de las pruebas y las capturas de la aplicación están en `evidencias/`. El archivo `evidencias/RESULTADOS.txt` registra los escenarios comprobados y el entorno de ejecución.
