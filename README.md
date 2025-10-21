# X-Road Example REST API <!-- omit in toc -->

The X-Road Example REST API demonstrates an implementation of a REST API service that can be integrated into X-Road 7 as a service provider information system.

## Table of Contents <!-- omit in toc -->

- [Software Requirements](#software-requirements)
- [Running the application locally](#running-the-application-locally)
  - [Extra Profiles](#extra-profiles)
    - [HTTPS](#https)
    - [mTLS](#mtls)
- [Accessing OpenAPI Specification and Swagger UI](#accessing-openapi-specification-and-swagger-ui)
  - [Default (HTTP) profile](#default-http-profile)
  - [HTTPS profile](#https-profile)
  - [HTTPS + mTLS profiles](#https--mtls-profiles)
- [Running the application inside a Docker container](#running-the-application-inside-a-docker-container)

## Software Requirements

* Java 17 or later
* Docker (*optional*)

## Running the application locally

The fastest and easiest way to try out the application is by using the Spring Boot Gradle plugin. The only requirement
is to have Java 17 or later installed on your machine. This will run the application using `default` profile.

```bash
./gradlew bootRun
```

### Extra Profiles

#### HTTPS

Enables secure communication over HTTPS. Use this profile to run the API with SSL/TLS.

```bash
./gradlew bootRun --args='--spring.profiles.active=https'
```

#### mTLS

Enables mutual TLS (client certificate authentication). Can be used with X-Road Security Server in mTLS configuration.
For more information, refer to [X-Road Security Server User Guide -> Communication with Information Systems](https://github.com/nordic-institute/X-Road/blob/develop/doc/Manuals/ug-ss_x-road_6_security_server_user_guide.md#9-communication-with-information-systems).

> [!IMPORTANT]
>
> * mTLS profile requires `https` profile
> * Bundled [client certificate](./src/main/resources/keystore/client/pem/certificate.pem) and [private key](./src/main/resources/keystore/client/pem/private-key.pem) can be imported and used in browser to test mTLS connection.
> * When using mTLS with X-Road Security Server, make sure to:
>   * import the client certificate to Security Server's trusted certificates
>   * download the server certificate from Security Server and replace the existing [client certificate](./src/main/resources/keystore/client/pem/certificate.pem)

```bash
./gradlew bootRun --args='--spring.profiles.active=https,mtls'
```

## Accessing OpenAPI Specification and Swagger UI

### Default (HTTP) profile

`http` profile runs on port `8080`

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI specification: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### HTTPS profile

`https` profile runs on port `8443`. The browser may warn about a self-signed certificate. You can safely ignore this warning.

- Swagger UI: [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html)
- OpenAPI specification: [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs)

### HTTPS + mTLS profiles

> [!IMPORTANT]
> In order to access swagger and OpenAPI specification, you must import the provided [client certificate](./src/main/resources/keystore/client/pem/certificate.pem) and [private key](./src/main/resources/keystore/client/pem/private-key.pem) into your browser.

- Swagger UI: [https://localhost:8443/swagger-ui/index.html](https://localhost:8443/swagger-ui/index.html)
- OpenAPI specification: [https://localhost:8443/v3/api-docs](https://localhost:8443/v3/api-docs)

## Running the application inside a Docker container

You can create a Docker image to run the application inside a container, using the provided Dockerfile:

```bash
docker build -t example-restapi .
```

After the image is built, you can run the container using `default` profile:

```bash
docker run -p 8080:8080 example-restapi
```

To run the application using `https` profile inside the Docker container, use the following command:

```bash
docker run -p 8080:8443 -e SPRING_PROFILES_ACTIVE='https' example-restapi
```
