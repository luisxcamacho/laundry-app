# Lavandería Lagunilla — App de Escritorio (Piloto)

Aplicación de escritorio **100% offline** para llevar el registro de notas de lavandería en paralelo al sistema tradicional de notas en papel con calca.

Diseñada específicamente para equipos de bajos recursos (CPU Intel Atom D425, 2 GB RAM, Windows 7 64 bits, pantalla VGA de baja resolución) y para empaquetarse como una carpeta portable con JRE 8 incluido.

## Stack Tecnológico

- **Java 8** (Eclipse Temurin / Azul Zulu / Oracle JRE 8 x64)
- **Java Swing** (interfaz de alto contraste, letra grande 18–24 pt, inicio maximizado)
- **SQLite** (`sqlite-jdbc 3.42.0.0`, base de datos en un solo archivo local `data/laundry.db`)
- **Maven** (con `maven-shade-plugin` para generar un `.jar` ejecutable con dependencias incluidas)

## Estructura del Proyecto (MVC Simple)

```text
src/main/java/com/laundry/
├── model/          # Entidades: Cliente, Servicio, Nota, DetalleNota
├── dao/            # Acceso a SQLite (único lugar donde hay SQL)
├── service/        # Lógica de negocio (redondeo al peso, cálculo de entrega +2 días hábiles)
├── view/           # Interfaz Swing separada (UIStyles, PanelNuevaNota, PanelBuscarNotas, VentanaPrincipal)
└── Main.java       # Inicializa la BD y abre la ventana principal

src/main/resources/
├── schema.sql      # Definición de tablas e índices iniciales
└── icono.png       # Ícono de la ventana principal (opcional)
```

## Reglas de Negocio del Piloto

- **Folios reciclables:** El folio físico (`A-1` a `Z-100`) **no** es clave primaria; la BD usa un `id` autoincremental interno y muestra primero las notas más recientes.
- **Estados mínimos:** Solo `PENDIENTE` y `ENTREGADA` (al marcar entregada se liquida automáticamente el saldo).
- **Redondeo:** `total`, `a_cuenta` y `resta` se manejan en **pesos enteros** (`Math.round`).
- **Entrega sugerida:** Suma **2 días hábiles** (lunes a sábado, saltando domingo). Hora sugerida: `15:00` de lunes a viernes y `12:00` los sábados.

## Cómo compilar desde cero (Desarrollo)

**Requisitos:** JDK 8 y Maven (o IntelliJ IDEA).

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/luisxcamacho/laundry-app
   cd laundry-app
   ```
2. Compilar y empaquetar el `.jar` ejecutable:
   ```bash
   mvn clean package
   ```
3. El archivo ejecutable se genera en:
   ```text
   target/laundry-app-1.0-SNAPSHOT.jar
   ```
   *(Ignora el archivo que comienza con `original-`).*

La base de datos `data/laundry.db` se crea automáticamente la primera vez que arranca la aplicación.

## Despliegue Portable (Windows / USB)

1. Crear la siguiente estructura de carpetas:
   ```text
   LavanderiaLagunilla/
   ├── jre/                   # Contenido de JRE 8 x64 portable (debe existir jre\bin\javaw.exe)
   ├── app/
   │   ├── laundry.jar        # Renombrado desde target/laundry-app-1.0-SNAPSHOT.jar
   │   └── icono.ico          # Opcional, para el acceso directo en Windows
   ├── data/                  # Carpeta vacía (se genera laundry.db al abrir)
   └── iniciar.bat
   ```
2. Contenido de `iniciar.bat`:
   ```bat
   @echo off
   cd /d "%~dp0"
   start "" ".\jre\bin\javaw.exe" -Xmx256m -jar ".\app\laundry.jar"
   ```
3. Copiar la carpeta completa a `C:\LavanderiaLagunilla\` en la PC destino (no ejecutar directo desde la USB).
4. **Respaldos:** Copiar periódicamente el archivo `data\laundry.db` a una memoria USB.

## Acceso directo y arranque automático en Windows

- **Escritorio:** Clic derecho a `iniciar.bat` → *Enviar a* → *Escritorio (crear acceso directo)* y renombrar a `Lavandería Lagunilla`.
- **Anclar a la barra de tareas:** En *Propiedades → Destino*, anteponer `cmd.exe /c ` a la ruta (ej. `cmd.exe /c "C:\LavanderiaLagunilla\iniciar.bat"`).
- **Inicio automático:** Presionar `Win + R`, escribir `shell:startup` y pegar ahí una copia del acceso directo.