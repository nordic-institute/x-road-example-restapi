# X-Road Example REST API <!-- omit in toc -->

The X-Road Example REST API demonstrates an implementation of a REST API service that can be integrated into X-Road 7 as a service provider information system.

## Table of Contents <!-- omit in toc -->

- [Software Requirements](#software-requirements)
- [Certificate Generation](#certificate-generation)
  - [Server Certificate for HTTPS](#server-certificate-for-https)
  - [Client Certificates for mTLS](#client-certificates-for-mtls)
    - [Browser access using Self-Signed Client Certificate in mTLS setup](#browser-access-using-self-signed-client-certificate-in-mtls-setup)
    - [X-Road Security Server Certificate](#x-road-security-server-certificate)
    - [Trusted Client Certificate Bundle](#trusted-client-certificate-bundle)
- [Running the Application](#running-the-application)
  - [Supported Profiles](#supported-profiles)
  - [Environment variables](#environment-variables)
  - [Application URLs](#application-urls)
  - [Running Locally](#running-locally)
  - [Running with Docker](#running-with-docker)

## Software Requirements

* Java 21 or later
* Docker (*optional*)

## Certificate Generation

> [!NOTE]
> Certificate generation is **only required** for running the application with `https` or `mtls` profiles. If you're running with the default HTTP profile, you can skip this section.

The following examples generate certificates into `certs` folder at the project's root. If you'll change the location, ensure to update the paths in application configuration files or environment variables accordingly.

### Server Certificate for HTTPS

> [!NOTE]
> Accessing Swagger or OpenAPI specs in browser may cause a warning about the self-signed certificate. You can safely ignore it.

Generate a self-signed server certificate for HTTPS communication. This certificate is required for both `https` and `mtls` profiles.

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./certs/server-private-key.pem \
-out ./certs/server-certificate.pem \
-subj "/C=EE/O=Example/OU=Development/CN=localhost"
```

### Client Certificates for mTLS

Mutual TLS (mTLS) enables client certificate authentication. It can be used for secure communication with X-Road Security Server.
For more information, refer to [X-Road Security Server User Guide -> Communication with Information Systems](https://docs.x-road.global/Manuals/ug-ss_x-road_6_security_server_user_guide.html#9-communication-with-information-systems).
The following steps will generate a self-signed client certificate to allow browser to access Swagger UI and Security Server to consume the service.

> [!IMPORTANT]
>
> - mTLS profile requires `https` profile in the list of active profiles.

#### Browser access using Self-Signed Client Certificate in mTLS setup

To access [Swagger UI](https://localhost:8443/swagger-ui.html) using your browser, generate a certificate and import it into your browser.

* Generate client certificate:

```bash
openssl req -x509 -newkey rsa:4096 -days 365 -nodes \
-keyout ./certs/client-private-key.pem \
-out ./certs/client-certificate.pem \
-subj "/C=EE/O=Example/OU=Development/CN=client.localhost"
```

* Generate PKCS12 file for browser import:

> [!NOTE]
> You will be prompted to enter an export password. This password will be needed while importing the `p12` file into your browser.

```bash
openssl pkcs12 -export -in certs/client-certificate.pem -inkey certs/client-private-key.pem -out certs/client-certificate.p12
```

* Import it into your browser by following your browser's official documentation on how to import certificates.

#### X-Road Security Server Certificate

When integrating with X-Road Security Server:

- Import the `server-certificate.pem` (generated above) to Security Server's trusted certificates
- Download the Security Server's certificate to include in your trusted clients certificate bundle

> [!NOTE]
> The following steps assumes that the Security Server's certificate is named `xroad-server-cert.pem`

#### Trusted Client Certificate Bundle

This bundle will contain all trusted client certificates.

* Start with your browser certificate

```bash
cat certs/client-certificate.pem > certs/trusted-clients-bundle.pem
```

* Add X-Road Security Server certificate

```bash
cat certs/xroad-server-cert.pem >> certs/trusted-clients-bundle.pem
```

> [!TIP]
> You can add more client certificates to the bundle anytime:
>
> ```bash
> cat certs/another-client-cert.pem >> certs/trusted-clients-bundle.pem
> ```

---

## Running the Application

### Supported Profiles

The application supports three profiles:
- **`default` (HTTP)**: No SSL/TLS - No certificate required
- **`https`**: Enables HTTPS with a self-signed server certificate - Requires [server certificate for HTTPS](#server-certificate-for-https). Use for encrypted communication.
- **`mtls`**: Enables mutual TLS (client certificate authentication) in addition to HTTPS - Requires [server certificate for HTTPS](#server-certificate-for-https) + [Client Certificates for mTLS](#client-certificates-for-mtls). Use for secure, authenticated connections with X-Road Security Server.

### Environment variables

| Variable                                                                                                                    | Description                                                                                                       | Mandatory          | Example                                                                                                                                                                                                                                                                             |
|-----------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------|--------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `SSL_CERTIFICATE`                                                                                                           | Path to server certificate file.                                                                                  | `https` and `mtls` | `/certs/server-certificate.pem`                                                                                                                                                                                                                                                     |
| `SSL_CERTIFICATE_PRIVATE_KEY`                                                                                               | Path to server private key file.                                                                                  | `https` and `mtls` | `/certs/server-private-key.pem`                                                                                                                                                                                                                                                     |
| `CLIENT_CERTIFICATE`                                                                                                        | Path to trusted clients bundle.                                                                                   | `mtls`             | `/certs/trusted-clients-bundle.pem`                                                                                                                                                                                                                                                 |
| `RESTAPI_MEMBERS_0_CODE`,<br>`RESTAPI_MEMBERS_0_NAME`,<br>`RESTAPI_MEMBERS_0_MEMBERCLASS`,<br>`RESTAPI_MEMBERS_1_CODE`, ... | Optional. Override the default list of members. Set each member's properties using indexed environment variables. | No                 | `RESTAPI_MEMBERS_0_CODE=80419486`<br>`RESTAPI_MEMBERS_0_NAME=MTÜ Nordic Institute for Interoperability Solutions`<br>`RESTAPI_MEMBERS_0_MEMBERCLASS=NGO`<br>`RESTAPI_MEMBERS_1_CODE=12345678`<br>`RESTAPI_MEMBERS_1_NAME=Example Company OÜ`<br>`RESTAPI_MEMBERS_1_MEMBERCLASS=COM` |

### Application URLs

Once the application is running, you can access the following endpoints based on the active profile:

| Profile | Port | Swagger UI                                                                                   | OpenAPI Spec                                                             | Service URL                                        |
|---------|------|----------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|----------------------------------------------------|
| HTTP    | 8080 | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)   | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)   | [http://localhost:8080/](http://localhost:8080/)   |
| HTTPS   | 8443 | [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html) | [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs) | [https://localhost:8443/](https://localhost:8443/) |
| mTLS    | 8443 | [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html) | [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs) | [https://localhost:8443/](https://localhost:8443/) |

### Running Locally

The fastest and easiest way to try out the application is by using the Spring Boot Gradle plugin.

**Default (HTTP):**

```bash
./gradlew bootRun
```

**HTTPS:**

```bash
SSL_CERTIFICATE=certs/server-certificate.pem \
  SSL_CERTIFICATE_PRIVATE_KEY=certs/server-private-key.pem \
  ./gradlew bootRun --args='--spring.profiles.active=https'
```

**mTLS:**

```bash
SSL_CERTIFICATE=certs/server-certificate.pem \
  SSL_CERTIFICATE_PRIVATE_KEY=certs/server-private-key.pem \
  CLIENT_CERTIFICATE=certs/trusted-clients-bundle.pem \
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
  docker run -d -p 8443:8443 \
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
    -e CLIENT_CERTIFICATE=/certs/trusted-clients-bundle.pem \
    -v $(pwd)/certs:/certs \
    xrddev-example-restapi-dev
  ```

> [!TIP]
> You can customize the members list using environment variables when running the Docker container.  
> Supported `MEMBERCLASS` values are: `COM`, `GOV`, `NEE`, `NGO`.

**Override members list using environment variables:**
  ```bash
  docker run -d -p 8080:8080 \
    -e RESTAPI_MEMBERS_0_CODE=80419486 \
    -e RESTAPI_MEMBERS_0_MEMBERCLASS=NGO \
    -e RESTAPI_MEMBERS_0_NAME="MTÜ Nordic Institute for Interoperability Solutions" \
    -e RESTAPI_MEMBERS_1_CODE=12345678 \
    -e RESTAPI_MEMBERS_1_MEMBERCLASS=COM \
    -e RESTAPI_MEMBERS_1_NAME="Example Company OÜ" \
    -e RESTAPI_MEMBERS_2_CODE="202511-0001" \
    -e RESTAPI_MEMBERS_2_MEMBERCLASS=GOV \
    -e RESTAPI_MEMBERS_2_NAME="Example Governmental Organization" \
    xrddev-example-restapi-dev
  ```
