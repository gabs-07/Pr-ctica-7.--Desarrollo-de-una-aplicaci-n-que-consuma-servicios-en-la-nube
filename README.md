# NotifyApp – Práctica 7
## Instituto Politécnico Nacional · ESCOM · ISC 2020
### Desarrollo de aplicaciones móviles nativas – Firebase

---

## Descripción

Aplicación Android nativa en Kotlin que implementa:
- **Firebase Authentication** (registro, login, persistencia de sesión)
- **Firebase Firestore** (base de datos en tiempo real)
- **Firebase Cloud Messaging (FCM)** (notificaciones push)
- **Dos roles de usuario**: Usuario normal y Administrador
- **Protección de registro de administrador** con contraseña maestra

---

## Estructura del proyecto

```
NotifyApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/escom/notifyapp/
│   │   │   ├── model/
│   │   │   │   ├── User.kt
│   │   │   │   └── AppNotification.kt
│   │   │   ├── repository/
│   │   │   │   ├── AuthRepository.kt
│   │   │   │   └── NotificationRepository.kt
│   │   │   ├── service/
│   │   │   │   └── MyFirebaseMessagingService.kt
│   │   │   ├── ui/
│   │   │   │   ├── login/
│   │   │   │   │   ├── SplashActivity.kt
│   │   │   │   │   └── LoginActivity.kt
│   │   │   │   ├── register/
│   │   │   │   │   ├── RegisterActivity.kt
│   │   │   │   │   └── RegisterAdminActivity.kt
│   │   │   │   ├── home/
│   │   │   │   │   ├── MainActivity.kt
│   │   │   │   │   ├── NotificationsFragment.kt
│   │   │   │   │   ├── NotificationAdapter.kt
│   │   │   │   │   ├── UsersFragment.kt
│   │   │   │   │   └── UserListAdapter.kt
│   │   │   │   ├── admin/
│   │   │   │   │   └── AdminFragment.kt
│   │   │   │   └── profile/
│   │   │   │       └── ProfileFragment.kt
│   │   │   └── utils/
│   │   │       └── Extensions.kt
│   │   ├── res/
│   │   │   ├── layout/       (todos los XMLs de pantallas)
│   │   │   ├── menu/         (bottom_nav_menu.xml)
│   │   │   ├── drawable/     (iconos vectoriales)
│   │   │   ├── values/       (colors, strings, themes)
│   │   │   └── color/        (selector BottomNav)
│   │   └── AndroidManifest.xml
│   ├── google-services.json  ← REEMPLAZAR con el tuyo
│   └── build.gradle
├── functions/
│   ├── index.js              (Cloud Function para FCM)
│   └── package.json
├── firestore.rules           (Reglas de seguridad Firestore)
├── build.gradle
└── settings.gradle
```

---

## Requisitos previos

| Herramienta | Versión mínima |
|---|---|
| Android Studio | Hedgehog (2023.1.1) o superior |
| JDK | 17 |
| Android SDK | API 34 (compileSdk) / API 24 (minSdk) |
| Node.js | 18+ (para Cloud Functions) |
| Firebase CLI | `npm install -g firebase-tools` |

---

## PASO 1 – Configurar Firebase

### 1.1 Crear proyecto Firebase

1. Ir a [https://console.firebase.google.com](https://console.firebase.google.com)
2. Clic en **Agregar proyecto**
3. Nombre: `NotifyApp-ESCOM` (o el que prefieras)
4. Desactivar Google Analytics (opcional)
5. Clic en **Crear proyecto**

### 1.2 Agregar app Android

1. En la consola del proyecto → clic en el ícono de Android `</>`
2. **Package name**: `com.escom.notifyapp`
3. **Apodo**: NotifyApp
4. Clic en **Registrar app**
5. **Descargar `google-services.json`**
6. Copiar el archivo descargado a `app/google-services.json` (reemplazar el placeholder)

### 1.3 Habilitar Authentication

1. En Firebase Console → **Authentication** → **Comenzar**
2. Pestaña **Método de acceso** → Habilitar **Correo electrónico/contraseña**
3. Guardar

### 1.4 Crear base de datos Firestore

1. En Firebase Console → **Firestore Database** → **Crear base de datos**
2. Seleccionar **Modo de producción** (después se aplicarán las reglas)
3. Elegir ubicación: `us-central1` (o la más cercana)
4. Clic en **Listo**

### 1.5 Aplicar reglas de seguridad

1. En Firestore → pestaña **Reglas**
2. Copiar el contenido de `firestore.rules` y pegarlo
3. Clic en **Publicar**

### 1.6 Habilitar Cloud Messaging

1. En Firebase Console → **Cloud Messaging**
2. FCM se habilita automáticamente; solo verifica que esté activo
3. Anota la **Server key** (se usará en las Cloud Functions)

---

## PASO 2 – Desplegar la Cloud Function

La Cloud Function es el intermediario que envía las notificaciones FCM usando el Admin SDK. Esto evita exponer credenciales en el cliente.

```bash
# Instalar Firebase CLI (si no lo tienes)
npm install -g firebase-tools

# Autenticarse
firebase login

# Ir a la carpeta del proyecto
cd NotifyApp

# Inicializar Firebase en el proyecto (seleccionar Functions)
firebase init functions
# → Usar proyecto existente: NotifyApp-ESCOM
# → Lenguaje: JavaScript
# → No instalar dependencias con npm (lo haremos manual)

# Instalar dependencias de la función
cd functions
npm install
cd ..

# Desplegar
firebase deploy --only functions
```

Después del despliegue, Firebase te dará una URL como:
```
https://us-central1-TU_PROJECT_ID.cloudfunctions.net/sendNotification
```

**Actualizar esa URL** en `NotificationRepository.kt`:
```kotlin
private const val CLOUD_FUNCTION_URL =
    "https://us-central1-TU_PROJECT_ID.cloudfunctions.net/sendNotification"
```

---

## PASO 3 – Abrir en Android Studio

1. Abrir Android Studio → **Open** → seleccionar la carpeta `NotifyApp/`
2. Esperar que Gradle sincronice (puede tardar varios minutos la primera vez)
3. Verificar que `app/google-services.json` esté en su lugar
4. Conectar dispositivo Android o iniciar emulador (API 24+)
5. Clic en **Run ▶**

---

## Uso de la aplicación

### Contraseña maestra del desarrollador
```
ESCOM2026
```
Esta contraseña protege el registro de cuentas de administrador.
Para cambiarla: editar `AuthRepository.kt` → constante `MASTER_PASSWORD`.

### Flujo de usuario normal
1. Abrir la app → pantalla de Login
2. Registrarse con email y contraseña
3. Ver notificaciones recibidas (inicio)
4. Editar perfil personal

### Flujo de administrador
1. En Login → toca **"Acceso de administrador →"**
2. Completar nombre, email, contraseña + **contraseña maestra**
3. Una vez dentro, la barra inferior muestra dos opciones extra:
   - **Enviar**: panel para redactar y enviar notificaciones push
   - **Usuarios**: lista de todos los usuarios registrados
4. En el panel de envío:
   - Escribir título y cuerpo del mensaje
   - Seleccionar destinatarios (uno, varios, o todos)
   - Tocar **Enviar notificación**

---

## Arquitectura

```
UI Layer (Activities / Fragments)
        ↕ ViewBinding + Coroutines
Repository Layer (AuthRepository / NotificationRepository)
        ↕ Coroutines (await)
Firebase SDK (Auth, Firestore, FCM)
        ↕ HTTPS
Cloud Functions (Node.js) → FCM API
```

- **Sin ViewModel** por simplicidad (se puede agregar como mejora)
- **Coroutines** para operaciones asíncronas en IO thread
- **ViewBinding** para acceso seguro a vistas
- **ListAdapter + DiffUtil** para RecyclerViews eficientes

---

## Funcionalidades implementadas

| Requisito | Estado |
|---|---|
| Firebase Authentication (registro/login) | ✅ |
| Dos tipos de usuario (normal/admin) | ✅ |
| Contraseña maestra para admins | ✅ |
| Almacenamiento en Firestore | ✅ |
| FCM – recepción de notificaciones | ✅ |
| FCM – envío desde Cloud Functions | ✅ |
| Visualización de notificaciones | ✅ |
| Panel de envío (solo admin) | ✅ |
| Lista de usuarios (solo admin) | ✅ |
| Edición de perfil | ✅ |
| Persistencia de sesión | ✅ |
| Cierre de sesión | ✅ |
| Adaptación a distintos tamaños | ✅ |
| Notificaciones en barra de estado | ✅ |

---

## Posibles errores comunes

| Error | Solución |
|---|---|
| `google-services.json` no encontrado | Descargarlo de Firebase Console y copiarlo a `app/` |
| Gradle sync falla | File → Invalidate Caches / Restart |
| FCM token vacío | Ejecutar en dispositivo real con Google Play Services |
| Cloud Function 404 | Verificar que fue desplegada y actualizar la URL en el repo |
| Firestore permission denied | Revisar y publicar las reglas en `firestore.rules` |

---

*Instituto Politécnico Nacional – Escuela Superior de Cómputo*  
*Ingeniería en Sistemas Computacionales – Plan 2020*
