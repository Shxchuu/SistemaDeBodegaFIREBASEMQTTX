# Evaluación Final Unidad III - Programación Android
**Proyecto:** Sistema de Bodega (`com.example.sistemadebodega`)  
**Integración:** Firebase Realtime Database y Protocolo MQTT

---

## ¿Qué hace lo implementado con fireBase y MQTT
1. **`FirebaseActivity`:** Permite registrar empleados junto con su rol en la bodega hacia una base de datos externa en Firebase Realtime Database y consultar los registros almacenados en un `ListView`.
2. **`MqttActivity`:** Permite conectarse a un bróker MQTT público (`tcp://test.mosquitto.org:1883`), suscribirse a un tópico (`bodega/avisos`), publicar mensajes y visualizar en tiempo real los mensajes recibidos.

## Que se realizó

### Configuración y Base de Datos Externa en Firebase
- Se creó el proyecto **SistemaDeBodega** en Firebase Console y se vinculó la aplicación Android mediante el archivo `google-services.json` y las dependencias en Gradle.
- Se habilitó **Realtime Database** (`https://sistemadebodega-490f2-default-rtdb.firebaseio.com`) y se verificó el almacenamiento de los datos enviados desde la app bajo el nodo `empleados_bodega`.

![Base de datos en Firebase Realtime Database](Firebase.png)

### Formulario de Envío y Listado desde Firebase en Android
- En `FirebaseActivity` se diseñó un formulario (`activity_firebase.xml`) con ingreso de nombre de empleado, selección de rol mediante `Spinner` y dos botones: uno para enviar datos a Firebase y otro para recuperar y mostrar la lista almacenada.

![Formulario y listado de Firebase en Android](FirebaseAndroid.png)

### Integración de MQTT y Prueba con Cliente Externo (MQTTX)
- Se incorporaron las dependencias de **Eclipse Paho MQTT** y se configuró la conexión TCP hacia el bróker `test.mosquitto.org` en el puerto `1883`.
- Utilizando **MQTTX** conectado y suscrito al tópico `bodega/avisos`, se validaron los mensajes entre el cliente de escritorio y la aplicación Android.

![Pruebas de mensajería en MQTTX](MQTT.png)

### Envío y Recepción de Mensajes MQTT en la Aplicación Android
- En `MqttActivity` (`activity_mqtt.xml`) se implementó la conexión y suscripción al bróker en hilos secundarios (`ExecutorService`), el envío de mensajes con `publish()` y la recepción mediante `MqttCallback`, actualizando la lista de mensajes recibidos en pantalla.

![Pantalla de mensajería MQTT en Android](MQTTAndroid.png)

---

## Estructura
- `app/build.gradle.kts` y `gradle/libs.versions.toml`: Dependencias de Firebase Realtime Database y Eclipse Paho MQTT.
- `app/google-services.json`: Credenciales de conexión con el proyecto de Firebase.
- `app/src/main/AndroidManifest.xml`: Permisos de red (`INTERNET`, `ACCESS_NETWORK_STATE`) y declaración de `FirebaseActivity` y `MqttActivity`.
- `FirebaseActivity.java` / `activity_firebase.xml` / `model/EmpleadoFirebase.java`: Lógica y vista de envío y lectura en Firebase.
- `MqttActivity.java` / `activity_mqtt.xml`: Lógica y vista de conexión, publicación y suscripción MQTT.