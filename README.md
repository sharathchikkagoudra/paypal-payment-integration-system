# PayPal Payment Integration System

A microservices-based payment integration system built using **Java,
Spring Boot, and PayPal REST APIs**. It connects an E-Commerce
Storefront with PayPal Sandbox Standard Checkout, allowing customers to
initiate, approve, and complete payments.

## Architecture

The application consists of three independent Spring Boot services:

  --------------------------------------------------------------------------------------------------------
  Service                                               Port            Database         Responsibility
  ------------------------------------------- ------------------------- ---------------- -----------------
  `ecommerce-demo`                                     `8080`           `ecommerce_db`   E-Commerce
                                                                                         storefront,
                                                                                         checkout, order
                                                                                         management, and
                                                                                         receipts

  `payment_processing_service`                         `8082`           `payments`       Payment
                                                                                         processing,
                                                                                         transaction
                                                                                         management, and
                                                                                         Resilience4j
                                                                                         circuit breaker

  `paypal-provider-service-getting-started`            `8083`           ---              PayPal API
                                                                                         integration,
                                                                                         OAuth 2.0
                                                                                         authentication,
                                                                                         and payment
                                                                                         operations
  --------------------------------------------------------------------------------------------------------

## Payment Flow

1.  The customer selects a product and clicks **Buy with PayPal** on the
    E-Commerce Storefront.
2.  The Storefront sends a payment request to the Payment Processing
    Service.
3.  The Payment Processing Service communicates with the PayPal Provider
    Service.
4.  The PayPal Provider Service obtains an OAuth 2.0 access token and
    creates a PayPal order using the Create Order API.
5.  The customer is redirected to the PayPal Hosted Checkout Page to
    approve the payment.
6.  After approval, the backend calls the PayPal Capture API to capture
    the payment.
7.  The payment transaction and order information are updated in MySQL.
8.  The customer can view a receipt containing the order and payment
    details.

## PayPal APIs Used

  API             Purpose
  --------------- ------------------------------------------------
  OAuth 2.0       Obtain an access token for PayPal API requests
  Create Order    Create a PayPal checkout order
  Capture Order   Capture an approved PayPal order

## Technology Stack

-   **Language:** Java
-   **Backend:** Spring Boot
-   **Architecture:** Microservices
-   **Database:** MySQL
-   **Payment Gateway:** PayPal REST APIs v2 (Sandbox)
-   **Authentication:** OAuth 2.0
-   **Resilience:** Resilience4j Circuit Breaker
-   **Frontend:** HTML, CSS, JavaScript
-   **Build Tool:** Maven

## Project Structure

``` text
PayPal-Payment-Integration-System/
├── ecommerce-demo/
├── payment_processing_service/
│   └── processing-status-core/
└── paypal-provider-service-getting-started/
```

## Configuration

Set the following environment variables for each service before running
the application.

**E-Commerce Storefront (Port 8080)**

``` properties
DB_USERNAME=root
DB_PASSWORD=your_password
PAYMENT_SERVICE_BASE_URL=http://localhost:8082/v1/payments
ECOMMERCE_BASE_URL=http://localhost:8080
```

**Payment Processing Service (Port 8082)**

``` properties
DB_USERNAME=root
DB_PASSWORD=your_password
PAYPAL_PROVIDER_BASE_URL=http://localhost:8083
```

**PayPal Provider Service (Port 8083)**

``` properties
P_Client_Id=your_sandbox_client_id
P_Client_Secret=your_sandbox_client_secret
```

Keep your actual credentials out of the repository. Configure them
through your IDE run configurations or environment variables.

## Database Setup

Execute the following SQL scripts in MySQL:

1.  `ecommerce-demo/src/main/resources/db/migration/V1__init_ecommerce_schema.sql`
2.  `payment_processing_service/processing-status-core/src/main/resources/db/migration/v1__paymentdb_setup_ddl.sql`
3.  `payment_processing_service/processing-status-core/src/main/resources/db/migration/v2__paymentdb_masterdata_dml.sql`

Ensure the required databases and connection credentials are configured
before starting the services.

## How to Run

Start the services in this order:

1.  **PayPal Provider Service** --- port `8083`
2.  **Payment Processing Service** --- port `8082`
3.  **E-Commerce Storefront** --- port `8080`

After all services have started, open:

http://localhost:8080

Use a PayPal Sandbox buyer account to test the checkout and payment
flow.

## Author

**Sharath Chikkagoudra**

Java \| Spring Boot \| Microservices \| REST APIs \| MySQL
