# AulaGlobal - Docker

## Estructura de carpetas requerida

Antes de correr Docker, tu carpeta debe verse así:

```
AulaGlobal-Docker/
├── docker-compose.yml
├── init.sql
├── api-gateway/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
├── servicio-cursos/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
├── servicio-pizarra/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
└── servicio-eventos/
    ├── Dockerfile
    ├── pom.xml
    └── src/
```

## Pasos para correr con Docker

### 1. Preparar la carpeta
Copia los archivos del proyecto original dentro de cada subcarpeta
(pom.xml y carpeta src/ de cada proyecto de NetBeans).

### 2. Abrir terminal en la carpeta raíz
```
cd C:\Users\russo\Desktop\AulaGlobal-Docker
```

### 3. Construir y levantar todos los contenedores
```
docker-compose up --build
```
La primera vez tarda 5-10 minutos porque descarga las imágenes base
y compila cada proyecto con Maven dentro del contenedor.

### 4. Verificar que todo está corriendo
```
docker-compose ps
```
Debes ver 6 contenedores con estado "Up":
- aulaglobal-postgres
- aulaglobal-redis
- aulaglobal-cursos
- aulaglobal-pizarra
- aulaglobal-eventos
- aulaglobal-gateway

### 5. Ver logs en tiempo real
```
# Todos los servicios
docker-compose logs -f

# Solo un servicio
docker-compose logs -f servicio-cursos
```

### 6. Abrir el cliente web
Abre cliente-web/index.html en el navegador.
Todo funciona igual que antes porque los puertos son los mismos.

### 7. Detener todo
```
docker-compose down
```

### 8. Detener y borrar volúmenes (reset completo)
```
docker-compose down -v
```

## Comandos útiles

```bash
# Ver contenedores corriendo
docker ps

# Entrar a un contenedor
docker exec -it aulaglobal-postgres psql -U postgres -d aulaglobal

# Ver logs de un contenedor específico
docker logs aulaglobal-cursos

# Reiniciar un solo servicio
docker-compose restart servicio-cursos
```
