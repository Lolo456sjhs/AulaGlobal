# AulaGlobal — Prueba de Concepto
## Sistemas Distribuidos | Unidad 2

---

## Arquitectura implementada

```
[Cliente Web]  ──HTTP/REST──→  [API Gateway :8080]  ──HTTP──→  [Servicio Cursos :8081]
     │                                │                               │
     │                                └──────────────────────→  [Servicio Eventos :8083]
     │                                                                │
     └──WebSocket STOMP──→  [Servicio Pizarra :8082]          [Redis Pub/Sub]
                                       │
                               [PostgreSQL :5432]
```

## Comunicaciones implementadas

| Componentes                        | Protocolo       | Justificación                                   |
|------------------------------------|-----------------|------------------------------------------------|
| Cliente Web → API Gateway          | HTTP/REST       | Protocolo estándar; stateless; fácil de escalar |
| API Gateway → Servicio Cursos      | HTTP/REST       | Operaciones CRUD; semántica clara con métodos HTTP |
| API Gateway → Servicio Eventos     | HTTP/REST       | Delegación simple al publicador Redis           |
| Cliente Web → Servicio Pizarra     | WebSocket STOMP | Bidireccional en tiempo real; esencial para colaboración |
| Servicio Pizarra → Clientes        | WebSocket broadcast | Propagar trazos a todos sin polling          |
| Servicio Eventos ↔ Redis           | Pub/Sub         | Desacoplamiento; múltiples suscriptores; asíncrono |
| Servicios → PostgreSQL             | SQL/JDBC        | Persistencia estructurada; transaccional        |

---

## Requisitos previos

- **Java 17+** (JDK 17 o superior)
- **Apache Maven 3.8+** (integrado en NetBeans)
- **PostgreSQL 14+** corriendo en localhost:5432
- **Redis 7+** corriendo en localhost:6379
- **NetBeans IDE 19+**

### Instalar Redis en Windows
```
Redis para Windows
# Descargar desde: https://github.com/microsoftarchive/redis/releases
```


## Pasos para abrir en NetBeans

### 1. Preparar PostgreSQL
```sql
-- En pgAdmin o psql:
CREATE DATABASE aulaglobal;
-- Luego ejecutar database-setup.sql
```

### 2. Abrir proyectos en NetBeans

1. Abrir NetBeans
2. **File → Open Project**
3. Navegar a la carpeta `AulaGlobal/`
4. Abrir los 4 proyectos Maven **uno por uno**:
   - `api-gateway`
   - `servicio-cursos`
   - `servicio-pizarra`
   - `servicio-eventos`

### 3. Configurar credenciales PostgreSQL

Si tu PostgreSQL usa un usuario/password diferente, editar en:
- `servicio-cursos/src/main/resources/application.properties`
- `servicio-pizarra/src/main/resources/application.properties`

```properties
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD
```

### 4. Arrancar los servicios (en orden)

En NetBeans, click derecho sobre cada proyecto → **Run**:

1. **servicio-cursos** (puerto 8081) — esperar "Started"
2. **servicio-pizarra** (puerto 8082) — esperar "Started"
3. **servicio-eventos** (puerto 8083) — esperar "Started"
4. **api-gateway** (puerto 8080) — esperar "Started"

### 5. Abrir el Cliente Web

Abrir `cliente-web/index.html` directamente en el navegador:
```
File → Open → AulaGlobal/cliente-web/index.html
```

O desde terminal:
```bash
# Windows
start AulaGlobal\cliente-web\index.html

# Mac/Linux
open AulaGlobal/cliente-web/index.html
```

---

## Pruebas de comunicación

### Verificar que todo funciona
1. Al abrir el cliente web, presionar **"↺ Verificar servicios"**
2. Los 4 indicadores deben ponerse en verde

### Probar HTTP/REST (Servicio de Cursos)
1. Clic en **"+ Crear Curso (POST)"** → debe crear un curso en PostgreSQL
2. Clic en **"↺ Listar Cursos (GET)"** → debe traer los cursos de la BD
3. Ingresar IDs y clic en **"Inscribir Usuario"** → UPDATE en PostgreSQL

### Probar WebSocket (Pizarra Colaborativa)
1. Ingresar Curso ID y Usuario ID
2. Clic en **"Conectar WS"** → debe conectar via WebSocket STOMP
3. Dibujar en el canvas → los trazos se envían via WebSocket
4. **Abrir otra pestaña del navegador** con el mismo archivo
5. Conectarse al mismo curso desde la segunda pestaña
6. Al dibujar en una, debe aparecer en la otra en tiempo real ✨

### Probar Redis Pub/Sub (Servicio de Eventos)
1. Seleccionar tipo de evento y curso ID
2. Clic en **"📢 Publicar en Redis"** → publica en canal `aulaglobal:eventos`
3. Clic en **"📝 Iniciar Cuestionario"** → canal `aulaglobal:cuestionarios`
4. Clic en **"📁 Sincronizar Material"** → canal `aulaglobal:materiales`
5. Ver en la consola del **servicio-eventos** cómo Redis entrega los mensajes

---


