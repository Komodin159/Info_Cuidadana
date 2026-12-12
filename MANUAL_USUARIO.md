# Manual de usuario - Información Ciudadana Bogotá

## 1. Para qué sirve la app
Información Ciudadana Bogotá permite consultar información de trámites y servicios de Bogotá por categorías, resolver dudas con un asistente de chat y guardar el historial de conversaciones en el dispositivo.

La app funciona sin conexión a internet. Los datos se guardan solo en el teléfono.

## 2. Requisitos
- Teléfono Android 7.0 o superior.
- No requiere internet.
- No requiere crear cuenta con datos reales; el registro es local.

## 3. Primer uso

### 3.1 Pantalla de inicio de sesión
Al abrir la app aparece la pantalla de ingreso.

Opciones:
- **Ingresar**: escribe tu correo y contraseña.
- **Crear cuenta**: abre el formulario de registro.

Si ya habías iniciado sesión, la app entra directo al inicio.

### 3.2 Crear una cuenta
En “Crear cuenta” completa:
- Nombre.
- Correo electrónico.
- Contraseña (mínimo 8 caracteres).
- Confirmar contraseña.

Pulsa **Registrarme**. Si los datos son válidos, la cuenta se crea y la app entra al inicio.

### 3.3 Cuenta de administrador
La app crea una cuenta de administrador con las credenciales configuradas
en el archivo `local.properties` del proyecto:

- `ADMIN_CORREO=admin@gmail.com`
- `ADMIN_CONTRASENA=12345678`

Si ese archivo no define las credenciales, no se crea administrador.
Para compilar desde cero, copia `local.properties.example` como
`local.properties` y ajusta la ruta del SDK.
La cuenta es de prueba y debe cambiarse antes de una entrega real.

## 4. Pantalla de inicio
En Inicio verás:
- Saludo con tu nombre.
- Botón **Conversar**.
- Botón **Historial**.
- Botón **Configuración**.
- Botón **Administración** (solo para administradores).
- Lista de categorías de Bogotá.

Categorías disponibles:
- Trámites y documentos
- Transporte
- Salud
- Impuestos y pagos
- Servicios públicos

### 4.1 Consultar por categoría
1. Toca una categoría.
2. Se muestran las preguntas frecuentes de esa categoría.
3. Toca una pregunta para abrir el chat con la respuesta del asistente.

## 5. Conversar con el asistente
1. En Inicio pulsa **Conversar**.
2. El asistente saluda y muestra opciones.
3. Puedes escribir tu pregunta o tocar una opción.
4. El asistente responde con información de la base de datos local.
5. Si hace falta, el asistente pide un dato de seguimiento.
6. Al final pregunta: “¿Necesitas algo más?”.

Ejemplos:
- “Quiero pagar el predial”
- “Cómo recargo la TuLlave”
- “Dónde pido un certificado de residencia”

Si no encuentra respuesta, te sugerirá elegir una categoría o escribir con otras palabras.

## 6. Historial
En **Historial** puedes:
- Ver tus conversaciones anteriores.
- Abrir una conversación para leerla.
- Eliminar una conversación.
- Borrar todo el historial.

Para borrar una conversación:
1. Entra al historial.
2. Pulsa **Eliminar** en la conversación.
3. Confirma.

Para borrar todo:
1. Pulsa **Borrar todo**.
2. Confirma.

Las conversaciones borradas no se pueden recuperar.

## 7. Administración (solo administrador)
El botón **Administración** aparece solo cuando ingresas con la cuenta de administrador.

En esta pantalla puedes:
- Ver todas las preguntas.
- Filtrar por categoría.
- Crear una pregunta.
- Editar una pregunta.
- Gestionar sus respuestas.
- Eliminar una pregunta.

### 7.1 Crear una pregunta
1. Pulsa **Nueva**.
2. Selecciona la categoría.
3. Escribe la pregunta.
4. Escribe palabras clave separadas por coma. Ejemplo: `predial, impuesto predial, pagar predial`.
5. Escribe la primera respuesta.
6. Pulsa **Guardar**.

### 7.2 Editar una pregunta
1. Pulsa **Editar** en la pregunta.
2. Cambia los datos.
3. Pulsa **Guardar cambios**.
El campo **Respuesta** edita la primera respuesta. Las demás se gestionan con **Respuestas**.

### 7.3 Gestionar respuestas
1. Pulsa **Respuestas** en la pregunta.
2. Pulsa **Agregar** para crear una respuesta nueva.
3. Pulsa **Editar** o **Eliminar** en una respuesta existente.
4. Confirma el borrado.
El asistente muestra todas las respuestas de la pregunta separadas por líneas.

### 7.4 Eliminar una pregunta
1. Pulsa **Eliminar**.
2. Confirma.

Al eliminar una pregunta también se eliminan todas sus respuestas.

## 8. Configuración
En **Configuración** puedes:
- Aumentar o reducir el tamaño del texto (80% a 140%).
- Restablecer el tamaño al 100%.
- Borrar el historial.
- Ver la información de la aplicación.

El tamaño del texto se guarda y se mantiene al volver a abrir la app.

## 9. Cerrar sesión
En Inicio pulsa **Salir** y confirma en el aviso. La app vuelve a la
pantalla de inicio de sesión.

## 10. Problemas comunes

### No puedo ingresar
- Revisa que el correo esté bien escrito.
- Revisa la contraseña.
- Si no tienes cuenta, usa **Crear cuenta**.

### No aparece “Administración”
Solo aparece con la cuenta de administrador. Si el APK se compiló sin las
credenciales en `local.properties`, la app no creó esa cuenta.

### El asistente no entiende mi pregunta
- Escribe palabras más cortas, por ejemplo “predial”, “TuLlave”, “vacuna”.
- O toca una categoría en los chips.

### Borré el historial por error
No se puede recuperar. Las conversaciones estaban guardadas solo en el dispositivo.
