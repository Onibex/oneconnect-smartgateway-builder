# RBAC Permissions for Kafka Connect Builder

Para que la aplicación `builder` pueda desplegar los clusters de Kafka Connect dinámicamente y leer los credenciales de Kafka, se deben configurar los siguientes permisos en el Role/ClusterRole asociado a la ServiceAccount del pod del Builder.

> **Importante para el equipo de Infraestructura / Helm (Jose)**: Estos permisos asumen que la ServiceAccount actuará sobre el namespace `kafka` o donde se decida levantar el Connect.

## Recursos y Verbos Necesarios

### 1. Secrets (Core API `v1`)
El Builder necesita leer los secretos donde se encuentran las credenciales y URLs de Kafka y Schema Registry.
- **Recursos:** `secrets`
- **Verbos:** `get`, `list`, `watch`

### 2. Deployments (API `apps/v1`)
El Builder crea, actualiza (por idempotencia) y elimina los pods de Kafka Connect.
- **Recursos:** `deployments`
- **Verbos:** `get`, `list`, `watch`, `create`, `update`, `patch`, `delete`

### 3. Services (Core API `v1`)
El Builder levanta el servicio de red (puerto 8083) para la comunicación HTTP REST cross-namespace con Kafka Connect.
- **Recursos:** `services`
- **Verbos:** `get`, `list`, `watch`, `create`, `update`, `patch`, `delete`

---

## Ejemplo de Manifiesto Role (Kubernetes YAML)

```yaml
apiVersion: rbac.authorization.k8s.io/v1
kind: Role
metadata:
  namespace: kafka
  name: builder-kafka-connect-role
rules:
- apiGroups: [""]
  resources: ["secrets"]
  verbs: ["get", "list", "watch"]
- apiGroups: ["apps"]
  resources: ["deployments"]
  verbs: ["get", "list", "watch", "create", "update", "patch", "delete"]
- apiGroups: [""]
  resources: ["services"]
  verbs: ["get", "list", "watch", "create", "update", "patch", "delete"]
```
