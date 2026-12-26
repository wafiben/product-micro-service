# Local Docker Testing

## 1. Start the application

Start all services defined in `docker-compose.yml`:

```bash
docker compose up -d
```

To rebuild images before starting the containers:

```bash
docker compose up -d --build
```

## 2. Docker Images and Containers

Expected Docker images and services:

- `postgres` – PostgreSQL database image.
- `product_db` – Product database container.

> Note: An image is a template used to create containers. `postgres` is typically the image name, while `product_db` is
> the container or service name.

## 3. Stop and Remove Containers

Stop running containers without removing them:

```bash
docker compose stop
```

Stop and remove containers and the default Compose network:

```bash
docker compose down
```

## 4. Access the Application

Once the application is running, access it at:

[http://localhost:8080](http://localhost:8080)

## 5. Create a Shared Docker Network

To allow containers belonging to different Docker Compose projects to communicate, create a shared Docker network:

```bash
docker network create microservices-network
```

Attach the relevant services (such as Product Service and RabbitMQ) to this network in their respective Compose
configurations.

This allows services to communicate using their container names or network aliases.

## 6. View Container Logs

Display application logs:

```bash
docker logs product-managment
```

Follow logs in real time:

```bash
docker logs -f product-management
```

## 7. Automatically Remove Containers

The `--rm` option automatically removes a container after it stops.

Example:

```bash
docker run --rm postgres:15
```

This is useful for temporary containers that do not need to be retained after execution.