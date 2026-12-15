# Despliegue en AWS — Master Martini

Estado del backend al momento de escribir esto: **cinco microservicios Spring Boot 4.2 / Java 21**, cada uno con su base MySQL, y **auth como único emisor de JWT**. `catalogo`, `videos`, `usuarios` y `formulario` validan el token por su cuenta con el mismo secreto.

| Servicio | Puerto local | Base de datos | Responsabilidad |
| --- | --- | --- | --- |
| `auth` | 8083 | `mastermartini_auth` | Registro, login, emisión/validación de JWT, rol y estado |
| `usuarios` | 8084 | `mastermartini_usuarios` | Perfiles de los usuarios registrados |
| `catalogo` | 8081 | `mastermartini_catalogo` | Categorías |
| `videos` | 8082 | `mastermartini_videos` | Videos y PDF de recetas |
| `formulario` | 8085 | `mastermartini_formulario` | Consultas del formulario de contacto |

## 1. Arquitectura objetivo

```
                    Internet (app Android / navegador)
                                  │  HTTPS
                        ┌─────────▼──────────┐
                        │  ALB público        │  certificate ACM
                        │  reglas por ruta    │
                        └─────────┬──────────┘
        ┌───────────────┬─────────┼─────────┬───────────────┐
        │ /api/auth*    │/api/usuarios*│/api/categorias*│/api/videos*, /recetas*│/api/formulario*
   ┌────▼────┐   ┌──────▼─────┐ ┌──▼─────────┐ ┌──▼───────┐ ┌──▼──────────┐
   │  auth   │   │  usuarios  │ │  catalogo  │ │  videos  │ │ formulario  │   ECS Fargate
   └────┬────┘   └──────┬─────┘ └──┬─────────┘ └──┬───────┘ └──┬──────────┘
        │               │          │              │            │
        └───────────────┴──────────┴──────┬───────┴────────────┘
                                          │ 3306 (red privada)
                                  ┌───────▼────────┐
                                  │ RDS MySQL 8.4  │  5 bases
                                  └────────────────┘
```

Decisiones:

- **Un solo ALB con reglas por ruta.** Así la app Android mantiene **una sola `BASE_URL`** (la del ALB) en vez de cinco clientes Retrofit.
- **RDS MySQL con cinco bases**, no cinco instancias: el aislamiento es por base y por credenciales, y el costo baja mucho para un proyecto semestral.
- **El mismo `JWT_SECRET`** en las cinco tareas de ECS, guardado en **Secrets Manager**. Sin ese secreto compartido no se pueden validar tokens entre servicios.
- **`usuarios` recibe el alta interna de `auth`** con un token de servicio (rol `SERVICIO`, 60 s). Si `usuarios` está caído, el registro igual se completa y el perfil se crea al primer `/api/usuarios/me`.

## 2. Rutas y permisos (lo que se expone a Internet)

| Ruta | Método | Acceso |
| --- | --- | --- |
| `/api/auth/registro`, `/api/auth/login` | POST | público |
| `/api/auth/verificar` | GET | token |
| `/api/auth/credenciales/{id}/rol`, `/estado` | PATCH | ADMIN |
| `/api/usuarios/me` | GET, PUT | token (propias) |
| `/api/usuarios` | GET | ADMIN |
| `/api/usuarios/{id}` | GET, DELETE | ADMIN |
| `/api/usuarios/interno` | POST | SERVICIO (solo interno) |
| `/api/categorias` | GET | público |
| `/api/categorias` | POST, PUT, DELETE | ADMIN |
| `/api/videos` | GET | público |
| `/api/videos` | POST, PUT, DELETE | CHEF, ADMIN |
| `/recetas/*.pdf` | GET | público |
| `/api/formulario` | POST | público |
| `/api/formulario`, `/api/formulario/{id}` | GET, PATCH, DELETE | ADMIN |
| `/salud` | GET | público (health check del ALB) |

`/api/usuarios/interno` **no debe quedar accesible desde Internet**: en el ALB solo se publican las rutas de la tabla que sí son públicas o de usuario; el resto se resuelve por red interna.

## 3. Fase 0 — probar todo junto antes de subir

En el equipo, con Docker Desktop:

```bash
cd backend
docker compose up --build
```

Quedan los cinco servicios y MySQL. Verificación rápida:

```bash
curl http://localhost:8083/salud
curl http://localhost:8081/api/categorias

# login
curl -X POST http://localhost:8083/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"correo":"admin@mastermartini.cl","clave":"Admin123"}'

# con el token que devuelve
curl http://localhost:8084/api/usuarios/me -H "Authorization: Bearer <TOKEN>"
curl -X POST http://localhost:8085/api/formulario \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ana","correo":"ana@correo.cl","mensaje":"Quiero información de cursos."}'
```

Si esto responde bien, AWS es solo cambiar URL y credenciales.

## 4. Fase 1 — base de datos (RDS MySQL)

1. Crear un **grupo de subredes** con al menos dos subredes privadas.
2. Crear la instancia:

```bash
aws rds create-db-instance \
  --db-instance-identifier mastermartini-db \
  --engine mysql --engine-version 8.4.3 \
  --db-instance-class db.t4g.micro \
  --allocated-storage 20 --storage-type gp3 \
  --master-username admin --master-user-password '<PASSWORD_FUERTE>' \
  --vpc-security-group-ids sg-xxxxxxxx \
  --db-subnet-group-name mastermartini-subredes \
  --backup-retention-period 7 --no-publicly-accessible
```

3. Security group de RDS: **entrada 3306 solo desde el security group de las tareas ECS**, nunca `0.0.0.0/0`.
4. Conectarse desde una instancia o desde el bastión y ejecutar `docker/init.sql` (crea las cinco bases). Luego crear un usuario de aplicación por servicio o uno compartido con permisos solo sobre su base:

```sql
CREATE USER 'mm_auth'@'%' IDENTIFIED BY '<PASSWORD>';
GRANT ALL PRIVILEGES ON mastermartini_auth.* TO 'mm_auth'@'%';
-- repetir por servicio con su propia base
```

## 5. Fase 2 — secretos

Un secreto con las credenciales de base y otro con el secreto JWT (32 caracteres o más):

```bash
aws secretsmanager create-secret --name mastermartini/db \
  --secret-string '{"username":"mm_auth","password":"<PASSWORD>"}'

aws secretsmanager create-secret --name mastermartini/jwt \
  --secret-string '{"JWT_SECRET":"<CADENA_ALEATORIA_DE_64_CARACTERES>"}'

# generar una cadena segura:
openssl rand -base64 48
```

`JWT_SECRET` debe ser **idéntico en los cinco servicios**. Si cambia, todos los tokens emitidos dejan de servir.

## 6. Fase 3 — imágenes en ECR

Un repositorio por servicio:

```bash
for s in auth usuarios catalogo videos formulario; do
  aws ecr create-repository --repository-name mastermartini-$s --image-scanning-configuration scanOnPush=true
done
```

Construir y subir (mismo procedimiento que usa el workflow de GitHub Actions):

```bash
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <CUENTA>.dkr.ecr.us-east-1.amazonaws.com

cd backend/auth
docker build -t <CUENTA>.dkr.ecr.us-east-1.amazonaws.com/mastermartini-auth:1 .
docker push <CUENTA>.dkr.ecr.us-east-1.amazonaws.com/mastermartini-auth:1
```

Cada servicio trae su `Dockerfile` multi-etapa (compila con JDK 21 y deja solo el JRE). El contenedor escucha en **8080**.

## 7. Fase 4 — ECS Fargate

1. Crear el clúster:

```bash
aws ecs create-cluster --cluster-name mastermartini-backend
```

2. Registrar una **task definition por servicio**. Ejemplo para `auth` (los demás cambian imagen, variables y puerto):

```json
{
  "family": "mastermartini-auth",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512", "memory": "1024",
  "executionRoleArn": "arn:aws:iam::<CUENTA>:role/ecsTaskExecutionRole",
  "taskRoleArn": "arn:aws:iam::<CUENTA>:role/ecsTaskRole",
  "containerDefinitions": [{
    "name": "auth",
    "image": "<CUENTA>.dkr.ecr.us-east-1.amazonaws.com/mastermartini-auth:1",
    "portMappings": [{ "containerPort": 8080, "protocol": "tcp" }],
    "environment": [
      { "name": "SERVER_PORT", "value": "8080" },
      { "name": "DB_URL", "value": "jdbc:mysql://mastermartini-db.xxxx.us-east-1.rds.amazonaws.com:3306/mastermartini_auth?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" },
      { "name": "JPA_DDL_AUTO", "value": "update" },
      { "name": "USUARIOS_URL", "value": "http://usuarios.mastermartini.local:8080" }
    ],
    "secrets": [
      { "name": "DB_USERNAME", "valueFrom": "arn:aws:secretsmanager:us-east-1:<CUENTA>:secret:mastermartini/db:username::" },
      { "name": "DB_PASSWORD", "valueFrom": "arn:aws:secretsmanager:us-east-1:<CUENTA>:secret:mastermartini/db:password::" },
      { "name": "JWT_SECRET",  "valueFrom": "arn:aws:secretsmanager:us-east-1:<CUENTA>:secret:mastermartini/jwt:JWT_SECRET::" }
    ],
    "healthCheck": {
      "command": ["CMD-SHELL", "wget -qO- http://localhost:8080/salud || exit 1"],
      "interval": 30, "timeout": 5, "retries": 3, "startPeriod": 60
    },
    "logConfiguration": {
      "logDriver": "awslogs",
      "options": {
        "awslogs-group": "/ecs/mastermartini-auth",
        "awslogs-region": "us-east-1",
        "awslogs-stream-prefix": "ecs"
      }
    }
  }]
}
```

> La imagen `eclipse-temurin` no trae `wget`. Si el health check del contenedor falla por eso, usa el health check del **target group** del ALB (`/salud`) y quita el `healthCheck` de la tarea.

3. Crear el servicio:

```bash
aws ecs create-service \
  --cluster mastermartini-backend \
  --service-name mastermartini-auth \
  --task-definition mastermartini-auth:1 \
  --desired-count 1 --launch-type FARGATE \
  --network-configuration 'awsvpcConfiguration={subnets=[subnet-aaa,subnet-bbb],securityGroups=[sg-ecs],assignPublicIp=DISABLED}' \
  --load-balancers targetGroupArn=arn:aws:elasticloadbalancing:...,containerName=auth,containerPort=8080
```

Repetir para `usuarios`, `catalogo`, `videos` y `formulario`. Para que `auth` encuentre a `usuarios`:

- opción simple: **Cloud Map** con namespace `mastermartini.local` y servicios registrados (`usuarios.mastermartini.local`);
- opción alternativa: un **ALB interno** con la ruta `/api/usuarios/*` y `USUARIOS_URL=http://<alb-interno>/`.

4. Escalado: dejar `desired count = 1` y configurar *Application Auto Scaling* entre 1 y 3 tareas con objetivo de CPU 60 % cuando haya carga real.

## 8. Fase 5 — ALB y rutas

1. ALB público en dos subredes públicas, security group con 80/443.
2. Un **target group por servicio**, tipo `ip`, puerto 8080, health check `/salud` (código 200).
3. Reglas del listener (en este orden):

| Prioridad | Condición | Destino |
| --- | --- | --- |
| 10 | path `/api/auth/*` | tg-auth |
| 20 | path `/api/usuarios/*` | tg-usuarios |
| 30 | path `/api/categorias/*` | tg-catalogo |
| 40 | path `/api/videos/*` | tg-videos |
| 45 | path `/recetas/*` | tg-videos |
| 50 | path `/api/formulario/*` | tg-formulario |
| 100 | default | 404 fijo |

```bash
aws elbv2 create-rule --listener-arn <LISTENER> --priority 10 \
  --conditions Field=path-pattern,Values='/api/auth/*' \
  --actions Type=forward,TargetGroupArn=<TG-AUTH>
```

4. **HTTPS**: certificado en ACM para tu dominio y listener 443; redirigir 80 → 443. Android 9+ bloquea HTTP en claro, así que para producción hace falta HTTPS (o `usesCleartextTraffic` solo en pruebas).

## 9. Fase 6 — CI/CD

El repositorio ya trae `.github/workflows/backend-deploy.yml`: ejecuta las pruebas de los cinco módulos, construye la imagen, la sube a ECR y actualiza el servicio de ECS.

Configura una sola vez:

1. En AWS, crear un **OIDC provider** para `token.actions.githubusercontent.com`.
2. Crear un **role** con confianza en ese provider y permisos `ecr:*` (push) + `ecs:UpdateService`, `ecs:DescribeServices`.
3. En GitHub: *Settings → Secrets and variables → Actions* → `AWS_ROLE_ARN`.
4. Ajustar en el workflow `AWS_REGION` y `ECS_CLUSTER` si usas otros nombres.

## 10. Fase 7 — app Android

La app ya habla con los cinco servicios. El destino se elige con dos valores de `local.properties` (archivo local, no se sube a Git):

```properties
apiHost=api.mastermartini.cl
apiAlb=true
```

- `apiAlb=true` → `ConfiguracionApi` usa `https://<apiHost>/` para los cinco y el ALB reparte por ruta (sección 8).
- Sin `apiAlb` (local) → `http://<apiHost>:8081…8085/`: `192.168.x.x` en red local, `10.0.2.2` en emulador o `127.0.0.1` con `adb reverse` por USB.

Después: **Build → Build APK(s)** y reinstalar en el teléfono.

Pendiente del lado de la app: cerrar sesión automáticamente cuando el servidor responde 401 (hoy el token vence a las 2 h y hay que volver a iniciar sesión).

## 11. Sin swap: Fargate o una instancia con RAM suficiente

**ECS Fargate no usa swap.** No hay que configurar archivo de intercambio ni nada parecido: la memoria de la tarea es el límite estricto. Con `1 GB` por tarea y `-XX:MaxRAMPercentage=75` (ya está en cada `Dockerfile`) los cinco servicios caben sin paginación a disco. Si una tarea se queda corta, se sube a `1 GB / 0,5 vCPU` o `2 GB`, no se añade swap.

Si se elige el camino EC2 con `docker compose`, **no se crea swap**: se dimensiona la instancia por RAM real. Cinco JVM + MySQL necesitan **4 GB** (`t4g.medium`). Una instancia de 1–2 GB con swap solo esconde la falta de memoria y la demo se vuelve lenta o se cae; en ese caso es mejor levantar solo los servicios que se van a mostrar o pasar a Fargate.

## 12. Costos aproximados (us-east-1, 2026)

| Recurso | Configuración | USD/mes |
| --- | --- | --- |
| RDS MySQL | `db.t4g.micro`, 20 GB gp3 | ~20 |
| ECS Fargate | 5 tareas × 0,5 vCPU / 1 GB | ~45 |
| ALB | 1 balanceador + tráfico bajo | ~18 |
| ECR, CloudWatch, Secrets | uso mínimo | ~3 |
| **Total** | | **~85** |

Para el proyecto semestral, la alternativa barata es **una sola instancia EC2 `t4g.medium` (4 GB) con `docker compose`** (~25 USD/mes), sin swap, y apagar la instancia fuera de horario. Si el presupuesto es cero, el entorno local con `docker compose` cubre la demostración.

## 12. Checklist de aceptación

- [ ] `GET /salud` responde 200 en las cinco tareas.
- [ ] `POST /api/auth/login` con una cuenta demo devuelve token y rol.
- [ ] `GET /api/usuarios/me` con ese token devuelve el perfil y crea el registro si faltaba.
- [ ] `POST /api/usuarios/interno` **no** es accesible desde Internet.
- [ ] `POST /api/categorias` sin token responde 401; con token CHEF 403; con ADMIN 201.
- [ ] `POST /api/videos` con token CHEF funciona; con USUARIO da 403.
- [ ] `POST /api/formulario` sin token responde 201 y la consulta aparece en el listado del ADMIN.
- [ ] Un token alterado (un carácter cambiado) da 401 en los cinco servicios.
- [ ] Reiniciar una tarea no invalida los tokens ya emitidos (el secreto está en Secrets Manager).
- [ ] La app apunta al ALB por HTTPS y conserva la sesión al reabrir.

## 13. Pendientes técnicos antes de producción

- **Migraciones**: `JPA_DDL_AUTO=update` sirve para el desarrollo; en producción conviene `validate` + Flyway.
- **Refresh token**: hoy el token dura 2 h y hay que volver a iniciar sesión.
- **Backups y restauración** de RDS probados.
- **WAF / rate limiting** en `/api/auth/login` y `/api/formulario` (públicos).
- **Rotación del secreto JWT** sin dejar sin sesión a todos los usuarios (requiere aceptar tokens viejos durante una ventana).
