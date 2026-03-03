# Railway Deployment Guide

## Prerequisites
- [Railway account](https://railway.app) (free tier works)
- Git repository pushed to GitHub/GitLab

---

## Step 1 — Push to GitHub

Make sure your code is pushed:
```bash
git add .
git commit -m "chore: add Railway deployment config"
git push
```

---

## Step 2 — Create a Railway Project

1. Go to [railway.app](https://railway.app) → **New Project**
2. Choose **Deploy from GitHub repo** → select your repository

---

## Step 3 — Add Infrastructure Plugins

Inside your Railway project, click **New** → **Database**:

| Plugin | Purpose |
|--------|---------|
| **Redis** | Required by product-service for caching |
| **Kafka (Upstash)** | Required by order/inventory/notification/billing services |

Railway will inject these environment variables automatically:
- Redis → `REDIS_URL`
- Upstash Kafka → `KAFKA_BOOTSTRAP_SERVERS`, `KAFKA_SASL_JAAS_CONFIG`, etc.

---

## Step 4 — Create Services (one per microservice)

For **each** service below, click **New** → **GitHub Repo** → your repo, then configure:

### 4.1 — discovery-server (deploy FIRST)
| Setting | Value |
|---------|-------|
| Root Directory | `/` |
| Dockerfile Path | `discovery-server/Dockerfile` |
| Port | `8761` |

No additional env vars needed.

---

### 4.2 — auth-service
| Setting | Value |
|---------|-------|
| Root Directory | `/` |
| Dockerfile Path | `auth-service/Dockerfile` |

**Environment Variables:**
```
JWT_SECRET=your-strong-secret-here-min-32-chars
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```

---

### 4.3 — product-service
| Setting | Value |
|---------|-------|
| Root Directory | `/` |
| Dockerfile Path | `product-service/Dockerfile` |

**Environment Variables:**
```
REDIS_URL=<auto-injected by Railway Redis plugin>
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```

---

### 4.4 — order-service
| Setting | Value |
|---------|-------|
| Root Directory | `/` |
| Dockerfile Path | `order-service/Dockerfile` |

**Environment Variables:**
```
KAFKA_BOOTSTRAP_SERVERS=<from Upstash>
KAFKA_SECURITY_PROTOCOL=SASL_SSL
KAFKA_SASL_MECHANISM=SCRAM-SHA-256
KAFKA_SASL_JAAS_CONFIG=org.apache.kafka.common.security.scram.ScramLoginModule required username="<user>" password="<pass>";
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```

---

### 4.5 — inventory-service
Same Kafka env vars as order-service +
```
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```
Dockerfile Path: `inventory-service/Dockerfile`

---

### 4.6 — notification-service
Same Kafka env vars as order-service +
```
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```
Dockerfile Path: `notification-service/Dockerfile`

---

### 4.7 — billing-service
Same Kafka env vars as order-service +
```
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```
Dockerfile Path: `billing-service/Dockerfile`

---

### 4.8 — api-gateway (deploy LAST)
| Setting | Value |
|---------|-------|
| Root Directory | `/` |
| Dockerfile Path | `api-gateway/Dockerfile` |

**Environment Variables:**
```
JWT_SECRET=<same value as auth-service>
AUTH_SERVICE_URL=http://<auth-service-private-url>
PRODUCT_SERVICE_URL=http://<product-service-private-url>
ORDER_SERVICE_URL=http://<order-service-private-url>
NOTIFICATION_SERVICE_URL=http://<notification-service-private-url>
EUREKA_URI=http://<discovery-server-private-url>/eureka/
```

> The api-gateway is your **public entry point** — expose its Railway URL to users.

---

## Step 5 — How to find private URLs

In Railway, each service has an **internal hostname** visible under:
`Service → Settings → Networking → Private Networking`

Format: `http://service-name.railway.internal:PORT`

---

## Step 6 — Deployment Order

Deploy in this order to avoid startup failures:

```
1. discovery-server
2. auth-service
3. product-service
4. order-service
5. inventory-service
6. notification-service
7. billing-service
8. api-gateway
```

---

## Environment Variable Summary

| Variable | Used By | Value |
|----------|---------|-------|
| `JWT_SECRET` | auth-service, api-gateway | any strong secret string |
| `EUREKA_URI` | all services | Railway internal discovery-server URL |
| `REDIS_URL` | product-service | auto-set by Railway Redis plugin |
| `KAFKA_BOOTSTRAP_SERVERS` | order, inventory, notification, billing | from Upstash |
| `KAFKA_SECURITY_PROTOCOL` | order, inventory, notification, billing | `SASL_SSL` |
| `KAFKA_SASL_MECHANISM` | order, inventory, notification, billing | `SCRAM-SHA-256` |
| `KAFKA_SASL_JAAS_CONFIG` | order, inventory, notification, billing | from Upstash credentials |
| `AUTH_SERVICE_URL` | api-gateway | Railway internal auth-service URL |
| `PRODUCT_SERVICE_URL` | api-gateway | Railway internal product-service URL |
| `ORDER_SERVICE_URL` | api-gateway | Railway internal order-service URL |
| `NOTIFICATION_SERVICE_URL` | api-gateway | Railway internal notification-service URL |

---

## Local Development (no Docker)

All services default to localhost when env vars are not set:
- Kafka: `localhost:9092`
- Redis: `localhost:6379`
- Eureka: `http://localhost:8761/eureka/`

Start order locally:
1. Start Zookeeper + Kafka + Redis
2. Run `discovery-server`
3. Run other services in any order
4. Run `api-gateway`
