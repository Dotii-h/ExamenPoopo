# ExamenPoopo - La Massa
Lugar de chambeo serio de pizzas.
- **01/12 (15:17):** Hicimos las vistas por separado (googleamos la forma de hacerlo) y dejamos el controlador principal que maneja la primera parte con 2 botones que llevan a **Pedido** y **Cliente**. *Ojo:* cada `.fxml` tiene su propio controlador; si los mezclas, no funcionan.
- **Cierre / Persistencia en BD:** Conectamos todo a MySQL usando **XAMPP + phpMyAdmin** (tuvimos drama de versiones con Workbench así que nos cambiamos a XAMPP y corrió al tiro).
- **Ajustes finales:** Agregamos comentarios explicativos en el código, actualizamos la tabla `pedidos` con las columnas que faltaban (`precio_total` y `tiempo_preparacion`), dejamos el script definitivo guardado en `database/la_massa_db.sql` y ya probamos que los datos persisten aunque cerremos la app.

---

## ¿Cómo se ocupa / levanta el proyecto? Una pequeña orientación no viene mal a nadie.

### 1. Levantar la Base de Datos
1. Abrir **XAMPP** y darle **Start** a **Apache** y **MySQL**.
2. Entrar a `http://localhost/phpmyadmin`.
3. Ir a la pestaña **SQL** (o **Importar**) y pegar el script que dejamos en **`database/la_massa_db.sql`** para crear `la_massa_db` con las tablas `clientes` y `pedidos` (conectadas `1:N` por `rut_cliente`).

### 2. Uso rápido dentro de la app
- **Gestión de clientes:** Registrar un cliente primero (con RUT y teléfono de 9 dígitos).
- **Pedidos y Cocina:** Elegir al cliente en el desplegable, armar la pizza o combo con un código único (ej. `PIZ-0001`), guardar y usar **Avanzar Estado** para moverlo en cocina (`Recibido` → `En Horno` → `Listo`).

---

## Integrantes
- Verónica Valdebenito
- Iván Montecino
