# ValenbiciAPI26T3 – Tarea 3

Proyecto Maven en Java (Eclipse) que conecta con la API REST de Valenbici (Valencia)
y guarda los datos de estaciones en una base de datos MySQL.

---

## Requisitos previos

| Herramienta | Versión mínima |
|-------------|---------------|
| Java JDK    | 17            |
| Eclipse IDE | 2023-xx       |
| MySQL       | 8.x           |
| Maven       | 3.8+          |

---

## 1. Importar el proyecto en Eclipse

1. Abre Eclipse.
2. **File → Import → Maven → Existing Maven Projects**.
3. Selecciona la carpeta raíz `ValenbiciAPI26T3/`.
4. Pulsa **Finish**.
5. Haz clic derecho sobre el proyecto → **Maven → Update Project** (Alt+F5).

---

## 2. Instalar WindowBuilder (diseñador visual Swing)

*(Solo si quieres editar el JFrame visualmente)*

1. **Help → Eclipse Marketplace**.
2. Busca `WindowBuilder`.
3. Instala **WindowBuilder – Swing Designer**.
4. Reinicia Eclipse.

---

## 3. Preparar la base de datos MySQL

Abre **MySQL Workbench** y ejecuta el fichero:

```
src/main/resources/crear_base_datos.sql
```

Esto crea el schema `valenbicibd` y la tabla `historico`.

---

## 4. Configurar las credenciales MySQL

Edita la clase `ConexionBDD.java` y ajusta estas constantes si es necesario:

```java
private static final String USER = "root";
private static final String PASS = "123456789";
private static final String URL  = "jdbc:mysql://localhost:3306/valenbicibd"
                                 + "?useSSL=false&serverTimezone=Europe/Madrid";
```

---

## 5. Ejecutar la aplicación

### Desde Eclipse
Clic derecho sobre `ConexionBDD.java` → **Run As → Java Application**.

### Desde Maven (terminal)
```bash
mvn compile exec:java
```

---

## 6. Uso de la interfaz gráfica

| Botón | Acción |
|-------|--------|
| **Datos** | Llama a la API del Geoportal de Valencia y muestra los datos de N estaciones en el área de texto. |
| **Conectar** | Establece la conexión JDBC con MySQL. El estado se muestra a la derecha. |
| **Añadir a BDD** | Inserta los datos obtenidos en la tabla `historico`. Requiere haber pulsado *Datos* y *Conectar* antes. |
| **Cerrar Conexión** | Cierra la conexión con la base de datos. |

---

## Estructura del proyecto

```
ValenbiciAPI26T3/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── es/gva/edu/iesjuandegaray/bicis/
        │       ├── ConexionBDD.java          ← JFrame principal
        │       ├── DatosJSon.java            ← Consumo de la API REST
        │       └── ConversionGeoLongLat.java ← Conversión UTM → Lat/Lon
        └── resources/
            └── crear_base_datos.sql          ← Script SQL
```

---

## Dependencias Maven (pom.xml)

| Librería | Uso |
|----------|-----|
| `mysql-connector-j 9.2.0` | Driver JDBC para MySQL |
| `httpclient 4.5.13` | Peticiones HTTP a la API |
| `json 20210307` | Parseo del JSON de la API |
| `proj4j 1.4.1` | Conversión de coordenadas UTM → GPS |
# ValenbiciAPI26T3
