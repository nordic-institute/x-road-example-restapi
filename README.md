# X-Road Example REST API <!-- omit in toc -->

The X-Road Example REST API demonstrates an implementation of a REST API service that can be integrated into X-Road 7 as a service provider information system.

## Table of Contents <!-- omit in toc -->

- [Software Requirements](#software-requirements)
- [Certificate Generation](#certificate-generation)
  - [HTTPS Certificates](#https-certificates)
  - [mTLS Certificates](#mtls-certificates)
- [Running the Application](#running-the-application)
  - [Supported Profiles](#supported-profiles)
  - [Application URLs](#application-urls)
  - [Running Locally](#running-locally)
  - [Running with Docker](#running-with-docker)
  - [Running with Docker Compose](#running-with-docker-compose)

## Software Requirements

* Java 21 or later
* Docker (*optional*)

## Certificate Generation

> [!NOTE]
> Certificate generation is **only required** for running the application with `https` or `mtls` profiles. If you're running with the default HTTP profile, you can skip this section.

All generated certificates will be stored in the [certs](./certs) folder at the project root.

### HTTPS Certificates

Generate a self-signed server certificate for HTTPS communication:

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./certs/server-private-key.pem \
-out ./certs/server-certificate.pem \
-subj "/C=EE/O=NIIS/OU=Development/CN=localhost"
```

> [!NOTE]
> Accessing Swagger or OpenAPI specs in browser may cause a warning about the self-signed certificate. You can safely ignore it.

### mTLS Certificates

Mutual TLS (mTLS) enables client certificate authentication. It can be used with X-Road Security Server in mTLS configuration.
For more information, refer to [X-Road Security Server User Guide -> Communication with Information Systems](https://github.com/nordic-institute/X-Road/blob/develop/doc/Manuals/ug-ss_x-road_6_security_server_user_guide.md#9-communication-with-information-systems).

> [!IMPORTANT]
> * mTLS profile requires `https` profile in the list of active profiles.
> * Generated `client-certificate.pem` and `client-private-key.pem` will be generated in the [certs folder](./certs/).
> * To access [Swagger UI](https://localhost:8443/swagger-ui.html):
>   * Generate a PKCS12 file (`.p12` file) using the command below.
>   * Import it into your browser by following your browser's official documentation on how to import certificates.
> * When using mTLS with X-Road Security Server, make sure to:
>   * import the `server-certificate.pem`, which will be generated in the [certs folder](./certs/), to Security Server's trusted certificates
>   * download the Security Server's certificate, rename it `server-certificate.pem`, then place it into [certs folder](./certs/)

**1. Generate server certificate** (if not already generated in HTTPS section):

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./certs/server-private-key.pem \
-out ./certs/server-certificate.pem \
-subj "/C=EE/O=NIIS/OU=Development/CN=localhost"
```

**2. Generate client certificate:**

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./certs/client-private-key.pem \
-out ./certs/client-certificate.pem \
-subj "/C=EE/O=NIIS/OU=Development/CN=client.localhost"
```

**3. Generate PKCS12 file for browser import (optional):**

> [!NOTE]
> You will be prompted to enter an export password. This password will be required when importing the certificate into your browser. Follow your browser's official documentation on how to import certificates.

```bash
openssl pkcs12 -export -in certs/client-certificate.pem -inkey certs/client-private-key.pem -out certs/client-certificate.p12
```

---

## Running the Application

### Supported Profiles

The application supports three profiles:
- **`default` (HTTP)**: No SSL/TLS - No certificate required
- **`https`**: Enables HTTPS with a self-signed server certificate - Requires [HTTPS certificates](#https-certificates). Use for encrypted communication.
- **`mtls`**: Enables mutual TLS (client certificate authentication) in addition to HTTPS - Requires [mTLS certificates](#mtls-certificates). Use for secure, authenticated connections (e.g., with X-Road Security Server).

### Application URLs

Once the application is running, you can access the following endpoints based on the active profile:

| Profile | Port | Swagger UI                                                                                   | OpenAPI Spec                                                              | Service URL                                        |
|---------|------|----------------------------------------------------------------------------------------------|---------------------------------------------------------------------------|----------------------------------------------------|
| HTTP    | 8080 | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)   | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)    | [http://localhost:8080/](http://localhost:8080/)   |
| HTTPS   | 8443 | [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html) | [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs)  | [https://localhost:8443/](https://localhost:8443/) |
| mTLS    | 8443 | [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html) | [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs)  | [https://localhost:8443/](https://localhost:8443/) |

### Running Locally

The fastest and easiest way to try out the application is by using the Spring Boot Gradle plugin.

**Default (HTTP):**

```bash
./gradlew bootRun
```

**HTTPS:**

```bash
./gradlew bootRun --args='--spring.profiles.active=https'
```

**mTLS:**

```bash
./gradlew bootRun --args='--spring.profiles.active=https,mtls'
```

---

### Running with Docker

**Build the Docker image:**

```bash
docker build -t xrddev-example-restapi-dev .
```

**Run with different profiles:**

* **Default (HTTP):**
  ```bash
  docker run -d -p 8080:8080 xrddev-example-restapi-dev
  ```

* **HTTPS:**
  ```bash
  docker run -d -p 9443:8443 \
    -e SPRING_PROFILES_ACTIVE='https' \
    -e SSL_CERTIFICATE=/certs/server-certificate.pem \
    -e SSL_CERTIFICATE_PRIVATE_KEY=/certs/server-private-key.pem \
    -v $(pwd)/certs:/certs \
    xrddev-example-restapi-dev
  ```

* **mTLS:**
  ```bash
  docker run -d -p 8443:8443 \
    -e SPRING_PROFILES_ACTIVE='https,mtls' \
    -e SSL_CERTIFICATE=/certs/server-certificate.pem \
    -e SSL_CERTIFICATE_PRIVATE_KEY=/certs/server-private-key.pem \
    -e CLIENT_CERTIFICATE=/certs/client-certificate.pem \
    -v $(pwd)/certs:/certs \
    xrddev-example-restapi-dev
  ```

---

### Running with Docker Compose

Docker Compose configuration files are available in the [docker-compose](docker-compose) folder.

**Environment variables** for certificate configuration:

| Environment                   | Description                     | Required for `http` | Required for `https` | Required for `mtls` | Example                         |
|-------------------------------|---------------------------------|---------------------|----------------------|---------------------|---------------------------------|
| `SSL_CERTIFICATE`             | Path to server certificate file | No                  | Yes                  | Yes                 | `/certs/server-certificate.pem` |
| `SSL_CERTIFICATE_PRIVATE_KEY` | Path to server private key file | No                  | Yes                  | Yes                 | `/certs/server-private-key.pem` |
| `CLIENT_CERTIFICATE`          | Path to client certificate file | No                  | No                   | Yes                 | `/certs/client-certificate.pem` |

**Run with different profiles:**

* **Default (HTTP):**
  ```bash
  docker-compose -f docker-compose/docker-compose.yaml up -d
  ```

* **HTTPS:**
  ```bash
  docker-compose -f docker-compose/docker-compose.https.yaml up -d
  ```

* **mTLS:**
  ```bash
  docker-compose -f docker-compose/docker-compose.mtls.yaml up -d
  ```

> [!NOTE]
> Make sure to generate the required certificates before running with `https` or `mtls` profiles. See the [Certificate Generation](#certificate-generation) section.
