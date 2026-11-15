# Proyecto 2 — Entrega única: Club Deportivo Séneca

Evolución del Proyecto 1 (DPOO, grupo G03). Parte del código de `Proyecto 1/Entrega 2/` y le agrega los torneos internos, las pruebas con JUnit y una consola por cada tipo de usuario.

## Contenido

| Carpeta | Qué tiene |
|---|---|
| `ClubDeportivoseneca/` | Proyecto Eclipse (Java 21). |
| `ClubDeportivoseneca/src/` | Código fuente, organizado en paquetes por área. |
| `ClubDeportivoseneca/test/` | Pruebas unitarias y de integración con JUnit 5. |
| `ClubDeportivoseneca/datos/` | Datos persistentes en archivos de texto. La aplicación los carga al iniciar y los guarda al terminar. |
| `ClubDeportivoseneca/diagramas/` | Diagramas de clases: fuente PlantUML (`.puml`) e imagen (`.png`). |

## Cómo ejecutar

Importe el proyecto en Eclipse (*File → Import → General → Existing Projects into Workspace*, carpeta `ClubDeportivoseneca/`). Requiere Java 21; JUnit 5 ya está en el build path.

El directorio de trabajo tiene que ser `ClubDeportivoseneca/`, porque la aplicación busca la carpeta `datos/` ahí (es el valor por defecto al correr desde Eclipse). Al iniciar, cada consola carga los datos de `datos/` (o crea el club de ejemplo si no hay datos) y guarda los cambios en esos mismos archivos.

### Consolas

Hay una consola, con su propio `main`, por cada tipo de usuario. En Eclipse: clic derecho sobre la clase → *Run As → Java Application*.

| Clase (`src/consola/`) | Usuarios | Ejemplos (login / password) |
|---|---|---|
| `ConsolaAdministrador` | Administrador | `admin` / `admin123` |
| `ConsolaEmpleado` | Entrenadores y fisioterapeutas | `carlos` / `carlos123`, `jaime` / `jaime123`, `pedro` / `pedro123` |
| `ConsolaJugador` | Socios, estudiantes y externos | `ana`, `luis`, `diego`... / `1234`. Estudiantes y externos se registran con su correo desde el menú de inicio. |

Todas piden iniciar sesión y cada una solo acepta a los usuarios de su tipo. Las tres heredan de `ConsolaBase`, que maneja la sesión, la carga y el guardado y los menús; la lectura y validación de las entradas está en `Entrada`. Para agregar una opción basta con registrarla en el método `armarMenu` de la consola que corresponda.

Desde una terminal, después de compilar en `bin/`:

```
java -cp bin consola.ConsolaAdministrador
java -cp bin consola.ConsolaEmpleado
java -cp bin consola.ConsolaJugador
```

### Pruebas

Las pruebas están en `test/pruebas/`. En Eclipse: clic derecho sobre la carpeta `test` → *Run As → JUnit Test*. Las pruebas no tocan la carpeta `datos/`: usan el club de ejemplo y una carpeta temporal para la persistencia.

### Fecha simulada

Varias reglas dependen de la fecha (cupos preferenciales, turnos, reservas). Todas las consolas tienen la opción *Cambiar la fecha y hora (simulación)* para probarlas sin esperar.
