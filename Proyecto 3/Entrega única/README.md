# Proyecto 3 — Entrega única: Club Deportivo Séneca

Evolución del Proyecto 2 (DPOO, grupo G03). Parte del código de `Proyecto 2/Entrega única/` y reemplaza las consolas por una interfaz gráfica hecha con Swing, con gráficas para el administrador dibujadas con Java2D.

## Contenido

| Carpeta | Qué tiene |
|---|---|
| `ClubDeportivoseneca3/` | Proyecto Eclipse (Java 21). |
| `ClubDeportivoseneca3/src/` | Código fuente, organizado en paquetes por área. La interfaz gráfica está en `src/interfaz/`. |
| `ClubDeportivoseneca3/test/` | Pruebas unitarias y de integración con JUnit 5. |
| `ClubDeportivoseneca3/datos/` | Datos persistentes en archivos de texto, con datos de demostración para probar todas las funciones. La aplicación los carga al iniciar y los guarda después de cada acción y al cerrar. |
| `ClubDeportivoseneca3/diagramas/` | Diagramas de clases y de secuencia: fuente PlantUML (`.puml`) e imagen (`.png`). |

## Cómo ejecutar

Importe el proyecto en Eclipse (*File → Import → General → Existing Projects into Workspace*, carpeta `ClubDeportivoseneca3/`). Requiere Java 21; JUnit 5 ya está en el build path. No usa librerías externas.

El directorio de trabajo tiene que ser `ClubDeportivoseneca3/`, porque la aplicación busca la carpeta `datos/` ahí (es el valor por defecto al correr desde Eclipse). Si no hay datos, crea el club de ejemplo.

### Aplicación

La aplicación se ejecuta desde `interfaz.login.VentanaLogin` (clic derecho → *Run As → Java Application*). Después de iniciar sesión se abre la ventana del rol del usuario:

| Ventana | Usuarios | Ejemplos (login / password) |
|---|---|---|
| Administrador | Administrador | `admin` / `admin123` |
| Empleados | Entrenadores y fisioterapeutas | `carlos` / `carlos123`, `jaime` / `jaime123`, `pedro` / `pedro123` |
| Jugadores | Socios, estudiantes y externos | `ana`, `luis`, `diego`... / `1234`; estudiante `sara.m` / `1234`; externo `juan` / `1234`. Estudiantes y externos nuevos se registran con su correo con el botón *Registrarse*. |

Desde una terminal, después de compilar en `bin/`:

```
java -cp bin interfaz.login.VentanaLogin
```

### Fecha simulada

Varias reglas dependen de la fecha (cupos preferenciales, turnos, reservas, resultados). Todas las ventanas, incluida la de inicio de sesión, tienen abajo el botón *Cambiar fecha y hora (simulación)*. Los datos de demostración están pensados para el sábado **2026-12-05 a las 9:00**: fije esa fecha antes de iniciar sesión. La fecha simulada no se guarda.

### Gráficas

Están en la pantalla *Gráficas* del administrador: resultados de un equipo o un jugador (pastel), ingresos de 5 días sin impuestos (barras), evolución semanal del ranking (líneas) y uso de las instalaciones por hora (barras).

### Pruebas

Las pruebas están en `test/pruebas/`. En Eclipse: clic derecho sobre la carpeta `test` → *Run As → JUnit Test*. Las pruebas no tocan la carpeta `datos/`: usan el club de ejemplo y una carpeta temporal para la persistencia.
