<p align="center">
  <img src="./assets/poster.png" alt="SmartFlow StockSense AI Poster" width="850"/>
</p>

# SmartFlow StockSense Backend

Spring Boot backend service for the SmartFlow StockSense inventory management system.

## Overview

This repository contains the backend layer of StockSense, including:

- Product and SKU management
- Warehouse management
- Inventory management
- Import/export stock transactions
- Reorder alert management
- Database schema and seed data with Flyway
- Read/write integration with PostgreSQL schemas used by the AI service
- Basic Spring Security configuration for API access

> Note: Forecasting models are implemented in the separate `smartflow-stocksense-ai` service.  
> This backend stores core inventory data and exposes business APIs used by the frontend.

## Tech Stack

- Java 21
- Spring Boot 4.0.6
- Spring Security
- Spring Data JPA
- Flyway
- PostgreSQL
- Maven
- Docker

## Repository Structure

```text
smartflow-stocksense-backend/
├─ src/
│  ├─ main/
│  │  ├─ java/com/stocksense/backend/
│  │  │  ├─ config/
│  │  │  ├─ controller/
│  │  │  ├─ dto/
│  │  │  ├─ entity/
│  │  │  ├─ exception/
│  │  │  ├─ repository/
│  │  │  └─ service/
│  │  └─ resources/
│  │     ├─ db/migration/
│  │     ├─ application.yml
│  │     └─ application-docker.yml
│  └─ test/
├─ .mvn/
├─ Dockerfile
├─ pom.xml
├─ mvnw
├─ mvnw.cmd
├─ .gitignore
└─ README.md

Main APIs

GET    /api/products
POST   /api/products
GET    /api/products/{id}
PUT    /api/products/{id}
DELETE /api/products/{id}

GET    /api/warehouses
POST   /api/warehouses
GET    /api/warehouses/{id}
PUT    /api/warehouses/{id}
DELETE /api/warehouses/{id}

GET    /api/inventory
POST   /api/inventory
GET    /api/inventory/warehouse/{warehouseId}
GET    /api/inventory/product/{productId}/warehouse/{warehouseId}

GET    /api/transactions
POST   /api/transactions
GET    /api/transactions/product/{productId}

GET    /api/alerts
PATCH  /api/alerts/{id}/resolve

Local Configuration
Default local database connection:

spring:
  datasource:
    url: jdbc:postgresql://localhost:5450/smartgen
    username: app_user
    password: app_pass
AI service URL:

ai-service:
  base-url: http://localhost:8000
Docker Profile
When running inside Docker network, the backend uses:

spring:
  datasource:
    url: jdbc:postgresql://postgres:5432/smartgen

ai-service:
  base-url: http://stocksense-ai:8000