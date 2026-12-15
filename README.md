# PizzeriaApp - Desarrollo de Aplicaciones Moviles I

Proyecto academico del curso PMY2201, desarrollado progresivamente durante las semanas 1 a 8.

El proyecto implementa un sistema de gestion de pizzeria con Kotlin, incluyendo clientes, pizzas, pedidos, inventario, reparto y seguimiento.

El desarrollo comienza como aplicacion Kotlin/JVM y evoluciona hacia Android con Jetpack Compose, Material 3 y arquitectura MVVM.

## Tecnologias

- Kotlin y JDK 17
- IntelliJ IDEA y Android Studio
- Gradle con Kotlin DSL
- Jetpack Compose y Material Design 3
- ViewModel, LiveData, StateFlow y Coroutines
- Activity, Service, ContentProvider y BroadcastReceiver
- JUnit y AndroidJUnit4
- Git y GitHub

## Estructura del repositorio

- src/: proyecto Kotlin/JVM original de las primeras semanas.
- PizzeriaApp/: proyecto Android Studio.
- PizzeriaApp/app/: interfaz, Activities, ViewModels y pruebas.
- PizzeriaApp/datos/: entidades, servicios y repositorio de datos.
- PizzeriaApp/utilidades/: validaciones y herramientas comunes.
- evidencias/: capturas de entregas anteriores.

El proyecto Android utiliza tres modulos Gradle: app, datos y utilidades.

## Evolucion por semanas

### Semanas 1 a 3 - Fundamentos de Kotlin

Desarrollo de la logica de negocio de la pizzeria mediante programacion orientada a objetos.

- Entidades Cliente, Producto, Pedido y Repartidor.
- Herencia, polimorfismo y sobreescritura.
- Validacion de correos, telefonos y cantidades.
- Promociones y anotaciones.
- Reflection y sobrecarga de operadores.
- Comparacion de objetos y colecciones.
- Inventario y procesamiento seguro de pedidos.
- Calculo de totales y disponibilidad de repartidores.
- Pruebas y validaciones por consola.

Se conserva el proyecto original en la carpeta src/.

### Semana 4 - Android y Jetpack Compose

- Creacion del proyecto PizzeriaApp.
- Pantalla de bienvenida.
- Consulta de productos e inventario.
- Procesamiento de pedidos desde Android.
- Validacion en emulador.

### Semana 5 - Modularizacion

- Separacion en modulos app, datos y utilidades.
- Incorporacion de ViewModel, LiveData y Coroutines.
- Resumen dinamico de clientes y pedidos.
- Integracion de funcionalidades previas.

### Semana 6 - Navegacion y animaciones

- Menu desplegable.
- Pantallas de Inicio, Clientes, Productos y Pedidos.
- Animaciones Fade In y Fade Out.
- Indicadores de progreso.
- Operaciones asincronas y estados de carga.

### Semana 7 - Arquitectura MVVM

Reestructuracion siguiendo Model-View-ViewModel y principios SOLID y KISS.

- MainViewModel: informacion de inicio.
- RegistroViewModel: registro de clientes y pedidos.
- ConsultaViewModel: consulta de productos.
- PizzeriaRepositorio: interfaz de acceso a datos.
- RepositorioPizzeriaMemoria: implementacion en memoria.
- Composables separados de la logica de negocio.

El trabajo de esta semana se conserva integrado en la version final.

### Semana 8 - Aplicando Android UI

Incorporacion de componentes fundamentales de Android y mejoras de interfaz.

Activities:
- MainActivity: inicio y navegacion.
- NuevoPedidoActivity: formulario de pedidos.
- SeguimientoActivity: listado y actualizacion de estados.

Interfaz:
- Jetpack Compose y Material Design 3.
- Logotipo vectorial.
- OutlinedTextField y validacion de cantidad.
- LazyColumn para pedidos.
- Botones de actualizacion, cancelacion y comparticion.

Componentes Android:
- EntregaService: notificaciones y simulacion de entrega.
- PedidosProvider: consulta y exportacion CSV.
- ConexionReceiver: recepcion de eventos de conectividad.
- Intents explicitos entre Activities.
- Intents implicitos para compartir informacion.
- Intent Filter para abrir enlaces externos.

Enlace externo de prueba:
pizzeriaapp://pedido/confirmacion

## Arquitectura MVVM

La interfaz utiliza Jetpack Compose y recibe estados gestionados por los ViewModels.

Los ViewModels se comunican con PizzeriaRepositorio, que permite acceder a modelos y servicios de negocio mediante RepositorioPizzeriaMemoria.

Las tres Activities utilizan un repositorio compartido durante la vida del proceso Android.

## Ejecucion

### Proyecto Android

1. Abrir Android Studio.
2. Seleccionar la carpeta PizzeriaApp.
3. Sincronizar Gradle.
4. Iniciar un AVD o conectar un dispositivo Android.
5. Ejecutar el modulo app.

Entorno de pruebas: Windows, JDK 17 y AVD Medium_Phone_API_37.0.

### Proyecto Kotlin original

Abrir el proyecto en IntelliJ IDEA y ejecutar src/Main.kt.

## Compilacion y pruebas

Desde la carpeta PizzeriaApp, en PowerShell:

    .\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain

Con un emulador conectado:

    .\gradlew.bat :app:connectedDebugAndroidTest --console=plain

Se incluyen pruebas de integracion de la pizzeria, repositorio en memoria, MVVM, registro de pedidos y estados.

En S8 se verificaron tres pruebas instrumentadas sin fallos ni errores, incluyendo consultas y exportacion CSV mediante ContentProvider.

## Limitaciones conocidas

- Los datos se almacenan en memoria, sin base de datos persistente.
- El seguimiento de entregas es una simulacion.
- Las notificaciones requieren permiso del usuario.
- El servicio no garantiza continuar si Android termina forzosamente el proceso.
- El BroadcastReceiver registra eventos, pero la visualizacion del estado Wi-Fi quedo pendiente de ajuste.
- La ultima reinstalacion del APK no pudo completarse; previamente se verificaron las funcionalidades en el emulador.

## Entrega final

Sumativa Semana 8: Aplicando Android UI.

La entrega contiene el proyecto Android Studio, codigo Kotlin, arquitectura MVVM, componentes Android y pruebas.

Las capturas finales de S8 se entregan como ZIP complementario.

Tag de la entrega original: s8-entrega.

## Repositorio

https://github.com/mzunigaccc/app-moviles

Proyecto desarrollado con fines academicos para Duoc UC.