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
## Swagger UI
You can explore and test the API using Swagger UI:

Swagger UI URL: http://localhost:8080/api/swagger-ui/index.html#/
Swagger DOCS URL: http://localhost:8080/api/v3/api-docs

## Endpoints
This microservice includes the following endpoints:

`POST /api/transfer`: Transfer money between accounts.

`GET /api/accounts`: Retrieve a list of all accounts.

`GET /api/accounts/{accountId}`: Retrieve account details by account ID.

`GET /api/accounts/{accountId}/transactions`: Retrieve transaction history for a specific account.

## Mock Data
We have ten accounts(account-1...account-10)  and each of them has 10000 amount in its balance