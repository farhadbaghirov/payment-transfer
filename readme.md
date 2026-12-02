# Payment Transfer Microservice

This microservice provides a simple RESTful API for transferring money between accounts. It is designed to demonstrate a basic payment transfer system and can serve as a starting point for more complex financial applications.

## Requirements

- Maven(Java 21)
- Docker
- Docker Compose

## Usage

1. Clone this repository.

2. Build and Run the application using Maven and docker-compose:

   ```bash
   mvn clean package 
   docker-compose -f docker-compose.yaml up --build
   ```
## Web UI
The application ships with a browser-based web UI (plain HTML/CSS/JS) served from the same Spring Boot app. Because the servlet context path is `/api`, the UI is available at:

Web UI URL: http://localhost:8080/api/

The UI lets you transfer money, browse accounts and their transaction history, refund transactions, see live fee estimates and transfer limits, and read informational panels (FAQ, working hours, version, and reference lists).

## Swagger UI
You can explore and test the API using Swagger UI:

Swagger UI URL: http://localhost:8080/api/swagger-ui/index.html#/

Swagger DOCS URL: http://localhost:8080/api/v3/api-docs

## Endpoints
This microservice includes the following endpoints (all under `/api`):

`POST /api/transfer`: Transfer money between accounts.

`POST /api/transfers/{id}/refund`: Refund a previously completed transfer.

`GET /api/accounts`: Retrieve a paged list of all accounts.

`GET /api/accounts/{accountId}`: Retrieve account details by account ID.

`GET /api/accounts/{accountId}/transactions`: Retrieve transaction history for a specific account.

`GET /api/fees/estimate?amount=`: Estimate the transfer fee for a given amount.

`GET /api/limits`: Retrieve the minimum and maximum allowed transfer amounts.

`GET /api/faq`: Retrieve frequently asked questions.

`GET /api/working-hours`: Retrieve working hours.

`GET /api/version`: Retrieve the service version.

`GET /api/cities`: Retrieve the list of Azerbaijan cities.

`GET /api/countries`: Retrieve the list of world countries.

`GET /api/banks`: Retrieve the list of banks.

`GET /api/currencies`: Retrieve the list of supported currencies.

`GET /api/ping`: Operational health check (not used by the UI).

## Mock Data
There are ten accounts in DB

| Account ID | Balance |
|------------|---------|
| account-1  | 10000   |
| account-2  | 10000   |
| account-3  | 10000   |
| account-4  | 10000   |
| account-5  | 10000   |
| account-6  | 10000   |
| account-7  | 10000   |
| account-8  | 10000   |
| account-9  | 10000   |
| account-10 | 10000   |