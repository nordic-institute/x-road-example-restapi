# X-Road Example REST API <!-- omit in toc -->

The X-Road Example REST API demonstrates an implementation of a REST API service that can be integrated into X-Road 7 as a service provider information system.

## Table of Contents <!-- omit in toc -->

- [Software Requirements](#software-requirements)
- [Running the application locally](#running-the-application-locally)
  - [Default (HTTP)](#default-http)
  - [HTTPS](#https)
  - [mTLS (HTTPS + mutual TLS)](#mtls-https--mutual-tls)
- [Running the application inside a Docker container](#running-the-application-inside-a-docker-container)
- [Running the application inside Docker Compose or K8s](#running-the-application-inside-docker-compose-or-k8s)

## Software Requirements

* Java 17 or later
* Docker (*optional*)

## Running the application locally

The fastest and easiest way to try out the application is by using the Spring Boot Gradle plugin. The only requirement
is to have Java 17 or later installed on your machine. You can select which profile to run base on required scenario.

### Default (HTTP)

Runs the application using HTTP protocol (without SSL/TLS).

**Run:**

```bash
./gradlew bootRun
```

**URLs:**

* Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

* OpenAPI specification: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

* Service URL: [http://localhost:8080/](http://localhost:8080/)

---

### HTTPS

Enables secure communication over HTTPS using a self-signed server certificate.

> [!NOTE]
> Accessing Swagger or OpenAPI specs in browser may cause a warning about the self-signed certificate. You can safely ignore it.

**Generate server certificate:**

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./src/main/resources/keystore/pem/server-private-key.pem \
-out ./src/main/resources/keystore/pem/server-certificate.pem \
-subj "/C=EE/O=NIIS/OU=Development/CN=localhost"
```

**Run:**

```bash
./gradlew bootRun --args='--spring.profiles.active=https'
```

**URLs:**

* Swagger UI: [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html)
* OpenAPI specification: [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs)
* Service URL: [https://localhost:8443/](https://localhost:8443/)

---

### mTLS (HTTPS + mutual TLS)

Enables mutual TLS (client certificate authentication). Can be used with X-Road Security Server in mTLS configuration.
For more information, refer to [X-Road Security Server User Guide -> Communication with Information Systems](https://github.com/nordic-institute/X-Road/blob/develop/doc/Manuals/ug-ss_x-road_6_security_server_user_guide.md#9-communication-with-information-systems).

> [!IMPORTANT]
>
> * mTLS profile requires `https` profile in the list of active profiles.
> * Generated `client-certificate.pem` and `client-private-key.pem`, which will be generated in the [keystore/pem folder](./src/main/resources/keystore/pem/), can be imported and used in browser to test mTLS connection.
> * When using mTLS with X-Road Security Server, make sure to:
>   * import the `server-certificate.pem`, which will be generated in the [keystore/pem folder](./src/main/resources/keystore/pem/), to Security Server's trusted certificates
>   * download the Security Server's certificate, rename it `server-certificate.pem`, then place it into [keystore/pem folder](./src/main/resources/keystore/pem/)

**Generate server certificate:**

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./src/main/resources/keystore/pem/server-private-key.pem \
-out ./src/main/resources/keystore/pem/server-certificate.pem \
-subj "/C=EE/O=NIIS/OU=Development/CN=localhost"
```

**Generate client certificate:**

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./src/main/resources/keystore/pem/client-private-key.pem \
-out ./src/main/resources/keystore/pem/client-certificate.pem \
-subj "/C=EE/O=NIIS/OU=Development/CN=client.localhost"
```

**Run:**  

```bash
./gradlew bootRun --args='--spring.profiles.active=https,mtls'
```

**URLs:**

* Swagger UI: [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html)
* OpenAPI specification: [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs)
* Service URL: [https://localhost:8443/](https://localhost:8443/)

---

## Running the application inside a Docker container

**Build image:**  

You can create a Docker image to run the application inside a container, using the provided Dockerfile:

```bash
docker build -t xrddev-example-restapi-dev .
```

**Run the image:**

> [!NOTE]
> To run the application using `https` or `mtls` profiles inside the Docker container, make sure to generate the required certificates first

* To run the application using `default` profile (`HTTP`):

```bash
docker run -p 8080:8080 xrddev-example-restapi-dev
```

* To run the application using `https` profile:

```bash
docker run -p 8443:8443 -e SPRING_PROFILES_ACTIVE='https' xrddev-example-restapi-dev
```

* To run the application using `mtls` profile:

```bash
docker run -p 8443:8443 -e SPRING_PROFILES_ACTIVE='https,mtls' xrddev-example-restapi-dev
```

---

## Running the application inside Docker Compose or K8s

> [!NOTE]
> To run the application using `https` or `mtls` profiles inside the Docker container, make sure to generate the required certificates first or provide your own certificates.  

* Make sure to mount the certificates into the container using volume mounts. For example, to `/app/keystore/pem/` folder
* The following variables are used to configure the keystore path:

| Environment                 | Description                     | Required for `http` | Required for `https` | Required for `mtls` | Example                                  |
|-----------------------------|---------------------------------|---------------------|----------------------|---------------------|------------------------------------------|
| SSL_CERTIFICATE             | Path to server certificate file | No                  | Yes                  | Yes                 | /app/keystore/pem/server-certificate.pem |
| SSL_CERTIFICATE_PRIVATE_KEY | Path to server private key file | No                  | Yes                  | Yes                 | /app/keystore/pem/server-private-key.pem |
| CLIENT_CERTIFICATE          | Path to client certificate file | No                  | No                   | Yes                 | /app/keystore/pem/client-certificate.pem |
