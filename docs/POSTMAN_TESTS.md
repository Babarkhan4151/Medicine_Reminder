# Postman API Testing Guide for Medicine Reminder System

This document provides step-by-step instructions for importing and testing the external APIs used in the Medicine Reminder System app using Postman.

---

## Postman Collection File
- **Collection File**: `docs/MedicineReminder.postman_collection.json`
- **Postman Schema Version**: v2.1.0

---

## How to Import the Collection into Postman

1. Open **Postman**.
2. Click **Import** in the top-left corner.
3. Choose **Files** and select `docs/MedicineReminder.postman_collection.json` from the project repository.
4. Click **Import**. The collection **Medicine Reminder APIs** will appear in your Postman sidebar.

---

## API Requests & Test Specifications

### 1. openFDA Drug Label Search (GET)
- **Endpoint**: `https://api.fda.gov/drug/label.json`
- **Method**: `GET`
- **Query Parameters**:
  - `search`: `openfda.generic_name:"ibuprofen"`
  - `limit`: `1`
- **Expected Status Code**: `200 OK`
- **Expected Sample Response**:
```json
{
  "meta": {
    "disclaimer": "Do not rely on openFDA to make decisions regarding medical care...",
    "limit": 1
  },
  "results": [
    {
      "openfda": {
        "brand_name": ["IBUPROFEN"],
        "generic_name": ["IBUPROFEN"],
        "manufacturer_name": ["Major Pharmaceuticals"]
      },
      "purpose": ["Pain reliever/fever reducer"],
      "indications_and_usage": ["Temporarily relieves minor aches and pains..."],
      "dosage_and_administration": ["Do not take more than directed..."]
    }
  ]
}
```
- **Testing 404 Not Found**: Change query to `search=openfda.generic_name:"nonexistentdrugname12345"` -> Expected Status Code: `404 Not Found`.

---

### 2. JSONPlaceholder GET Posts (GET)
- **Endpoint**: `https://jsonplaceholder.typicode.com/posts`
- **Method**: `GET`
- **Query Parameters**:
  - `_limit`: `3`
- **Expected Status Code**: `200 OK`
- **Expected Sample Response**:
```json
[
  {
    "userId": 1,
    "id": 1,
    "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
    "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum..."
  },
  {
    "userId": 1,
    "id": 2,
    "title": "qui est esse",
    "body": "est rerum tempore vitae\nsequi sint nihil reprehenderit dolor beatae..."
  },
  {
    "userId": 1,
    "id": 3,
    "title": "ea molestias quasi exercitationem repellat qui ipsa sit aut",
    "body": "et iusto sed quo iure\nvoluptatem occaecati omnis..."
  }
]
```

---

### 3. JSONPlaceholder Sync Medicine (POST)
- **Endpoint**: `https://jsonplaceholder.typicode.com/posts`
- **Method**: `POST`
- **Headers**:
  - `Content-Type`: `application/json`
- **Request Body (raw JSON)**:
```json
{
  "title": "Panadol 500mg",
  "body": "Dosage: 500mg, Time: 08:00, Dates: 2025-01-01 to 2025-12-31, Instructions: Take after meals with water",
  "userId": 1
}
```
- **Expected Status Code**: `201 Created`
- **Expected Sample Response**:
```json
{
  "title": "Panadol 500mg",
  "body": "Dosage: 500mg, Time: 08:00, Dates: 2025-01-01 to 2025-12-31, Instructions: Take after meals with water",
  "userId": 1,
  "id": 101
}
```
