# Vehicle Insurance Management API

A backend development exercise built with **Java 17, Spring Boot, Spring Data JPA, Hibernate and H2**.

The project focuses on designing a REST API with layered architecture, applying validation and business rules, unit testing service-controller behaviour, and integrating a small external SOAP service.

The repository also contains a separate, standalone exercise demonstrating native Hibernate with XML-based entity mappings, instead of JPA annotations.

## Technologies

- Java 17
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Hibernate ORM
- H2 in-memory database
- Jakarta Bean Validation
- Spring Web Services (SOAP client and provider)
- JAXB
- Maven
- JUnit / Mockito / Spring Boot testing support

## Implemented Features

### Insurance Policy REST API

Base URL: `http://localhost:8080/api`

- Create an insurance policy.
- Retrieve all policies.
- Retrieve a policy by policy number.
- Retrieve policies belonging to a client (by `clientId`).
- Retrieve a policy's current status.
- Update a policy's status.
- Delete a policy.
- Validate incoming request data and handle exceptions.
- Calculate the monthly premium based on the selected insurance product's base premium, increased by a risk factor determined by the target vehicle's age.
- Enforce business rules, such as:
  - Vehicle/client ownership validation.
  - Active-product checks.
  - Prevention of overlapping non-cancelled policies for the same vehicle and product.
- Enforce only allowed policy status changes.

### SOAP Vehicle Integration

The main Spring Boot application acts as a SOAP client and calls a separate SOAP vehicle provider located in `soap-vehicle-provider/`.

- The provider exposes a contract-first SOAP service using a WSDL and XSD.
- After receiving a VIN, the provider returns vehicle details from its sample hard-coded vehicle data.
- The main application exposes a REST endpoint that forwards the VIN lookup to the SOAP provider.

**REST endpoint:**

```http
GET http://localhost:8080/soap/vehicles/{vin}
```

The SOAP provider runs on port `8081` and exposes its WSDL at:

```text
http://localhost:8081/ws/VehicleService.wsdl
```

### Standalone Native Hibernate Exercise

The `native-hibernate-xml/` directory contains a separate Maven project demonstrating native Hibernate configuration with XML mapping files and an H2 database.

It is independent of the main Spring Boot application.

## Project Structure

### Main Application

- `controller/` – REST endpoints for policies and the SOAP-to-REST vehicle lookup.
- `service/` – Business logic, such as policy management and premium calculation.
- `repository/` – Spring Data JPA database access.
- `entity/` – JPA entities.
- `dto/request/` and `dto/response/` – API request and response models (DTOs).
- `exception/` – Custom exceptions and global REST exception handling.
- `soap/client/` – SOAP client.
- `soap/config/` – SOAP client and marshaller configuration.
- `soap/model/` – JAXB request and response models/DTOs.

### Extra Modules

- `soap-vehicle-provider/` – Separate Spring Boot SOAP service, including its endpoint, WSDL and XSD.
- `native-hibernate-xml/` – Standalone native Hibernate and XML mapping exercise.

## Running the Applications

### 1. Main Insurance API

From the repository root:

```bash
mvn spring-boot:run
```

The main application starts at:

```text
http://localhost:8080
```

### 2. SOAP Vehicle Provider

In a second terminal, move into the provider directory and start it:

```bash
cd soap-vehicle-provider
mvn spring-boot:run
```

The SOAP provider starts at:

```text
http://localhost:8081
```

The main application's SOAP client is configured to call:

```text
http://localhost:8081/ws
```

Start the provider before testing the REST endpoint that uses the SOAP integration.

### 3. Native Hibernate XML Exercise

This is a separate Maven project. From the repository root:

```bash
cd native-hibernate-xml
mvn compile
```

Run its main class to execute the standalone Hibernate exercise and check the hard-coded CRUD operations.

## Database Configuration

The main application uses an H2 in-memory database.

| Property | Value |
|---|---|
| H2 Console | `http://localhost:8080/h2-console` |
| JDBC URL | `jdbc:h2:mem:insurance_db` |
| Username | `sa` |
| Password | Leave empty |

The database is in memory, so its data is reset when the application stops.

## Testing

The main application includes automated tests for:

- Policy controller.
- Policy service.
- Premium calculation service.

Run all automated tests from the repository root:

```bash
mvn test
```

## Manual REST API Testing

The REST API has been tested using **Thunder Client**.

**Base URL:**

```text
http://localhost:8080/api
```

Before creating policies, insert sample clients, products and vehicles into the H2 database.

CRUD endpoints for clients, products and vehicles are not implemented yet.

Open the H2 Console and use the connection details provided in the [Database Configuration](#database-configuration) section.

### Insert Sample Clients

```sql
INSERT INTO client (first_name, last_name, vat, email, phone)
VALUES
('Vicky', 'Kounadi', '123456789', 'vk@gmail.com', '6911111111'),
('Giannis', 'Stagakis', '987654321', 'gs@yahoo.com', '6922222222');
```

### Insert Sample Products

```sql
INSERT INTO product
(product_code, product_name, description, base_premium, active)
VALUES
('COMP', 'Comprehensive Cover', 'Full vehicle coverage', 100.00, TRUE),
('THIRD', 'Third Party Cover', 'Basic third party coverage', 150.00, TRUE);
```

### Insert Sample Vehicles

```sql
INSERT INTO vehicle
(registration_number, vin, manufacturer, model, manufacturing_year, client_id)
VALUES
('ΑΒΕ-1234', 'VEH00000000000001', 'SYM', 'Symphony', 2015, 1),
('ΖΗΙ-5678', 'VEH00000000000002', 'Opel', 'Agila', 2004, 2);
```

You can check the inserted records with:

```sql
SELECT * FROM client;
SELECT * FROM product;
SELECT * FROM vehicle;
SELECT * FROM insurance_policy;
```

## Policy API Requests

### Create a Policy

```http
POST /policies
```

Example JSON body:

```json
{
  "description": "Comprehensive motorbike insurance",
  "startDate": "2026-12-31",
  "endDate": "2027-05-01",
  "clientId": 1,
  "vehicleId": 1,
  "productId": 1
}
```

The monthly premium is assigned by the backend using the selected product's base premium. It is not supplied in the request.

### Retrieve All Policies

```http
GET /policies
```

### Retrieve a Policy by Policy Number

```http
GET /policies/{policyNumber}
```

Replace `{policyNumber}` with the policy number returned when creating a policy.

### Retrieve Policies by Client

```http
GET /clients/1/policies
```

### Retrieve a Policy's Status

```http
GET /policies/{policyNumber}/status
```

### Update a Policy's Status

```http
PATCH /policies/{policyNumber}/status
```

Example JSON body:

```json
{
  "status": "ACTIVE"
}
```

The service validates whether the requested status transition is allowed.

### Delete a Policy

```http
DELETE /policies/{policyNumber}
```

## Manual SOAP Integration Testing

Start both applications:

1. Start the SOAP provider on port `8081`.
2. Start the main application on port `8080`.

### Test the SOAP Provider Directly

The SOAP provider can be tested by sending a SOAP 1.1 request to:

```http
POST http://localhost:8081/ws
```

Set the following headers:

```http
Content-Type: text/xml; charset=utf-8
SOAPAction: "GetVehicle"
```

Use the following SOAP 1.1 request body as an example:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope
    xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
    xmlns:tns="http://myinsurance.com/VehicleService/schema">

    <soapenv:Header/>

    <soapenv:Body>
        <tns:getVehicleDetailsRequest>
            <tns:vin>VEH00000000000001</tns:vin>
        </tns:getVehicleDetailsRequest>
    </soapenv:Body>

</soapenv:Envelope>
```

The SOAP contract is available at:

```text
http://localhost:8081/ws/VehicleService.wsdl
```

### Test the REST-to-SOAP Integration

The REST endpoint that calls the SOAP provider can also be tested through the main application:

```http
GET http://localhost:8080/soap/vehicles/{vin}
```

Replace `{vin}` with a VIN available in the provider's sample vehicle data.

## Planned Improvements

- Implement Create / Retrieve / Update / Delete endpoints for clients, vehicles and products.
- Consider vehicle subclasses, such as car and motorbike.
- Complete JMS messaging integration.
- Add file operations (e.g. generate a contract file for a new active policy).
