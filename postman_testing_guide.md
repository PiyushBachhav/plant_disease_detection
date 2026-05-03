# 🌿 Plant Disease Detection System — Complete Postman Testing Guide

---

## 📋 Table of Contents

1. [Prerequisites — Before You Test](#1-prerequisites)
2. [Google Cloud Console Setup (OAuth2)](#2-google-cloud-console-setup)
3. [Start the Servers](#3-start-the-servers)
4. [Postman Setup — Environment Variables](#4-postman-environment-setup)
5. [Phase 1 — Auth APIs](#5-auth-apis)
6. [Phase 2 — Diagnosis Flow](#6-diagnosis-flow)
7. [Phase 3 — Admin Actions](#7-admin-actions)
8. [Phase 4 — Plants / Sections / Inventory](#8-plants-sections-inventory)
9. [Phase 5 — Dashboard](#9-dashboard-apis)
10. [Phase 6 — File Serving](#10-file-serving)
11. [Common Errors & Fixes](#11-common-errors--fixes)

---

## 1. Prerequisites

### ✅ 1.1 — PostgreSQL

Make sure PostgreSQL is running and the database exists:

```sql
-- Run in pgAdmin or psql
CREATE DATABASE plant_care;
```

Verify your `application.properties` matches your local setup:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/plant_care
spring.datasource.username=postgres
spring.datasource.password=passpos
```

> **Tip**: If your password is different, update `application.properties`.

---

### ✅ 1.2 — Java & Gradle

Confirm Java 21 is installed:
```powershell
java -version
# Expected: openjdk 21 or similar
```

---

### ✅ 1.3 — Python & FastAPI (ML Service)

```powershell
cd c:\pbl_project\plantdisease
pip install fastapi uvicorn torch torchvision pillow
```

Confirm `saved_model/plant_disease.pth` exists. If not, you need to train the model first with `train.py`.

---

### ✅ 1.4 — Postman

Download from: https://www.postman.com/downloads/

Install and open it. Create a **New Workspace** called `Plant Disease System`.

---

## 2. Google Cloud Console Setup

> **Skip this section if you don't need Google login** — all other APIs work without it.

### Step 1 — Create a Google Cloud Project

1. Go to: https://console.cloud.google.com/
2. Click **"Select a Project"** → **"New Project"**
3. Name it: `PlantDiseaseSystem`
4. Click **Create**

---

### Step 2 — Enable Google Identity API

1. In the left menu → **"APIs & Services"** → **"Library"**
2. Search for `Google Identity`
3. Click **"Google Identity Services"** → Click **Enable**

---

### Step 3 — Configure OAuth Consent Screen

1. Left menu → **"APIs & Services"** → **"OAuth consent screen"**
2. Choose **External** → Click **Create**
3. Fill in:
   - **App name**: `Plant Disease System`
   - **User support email**: your Gmail
   - **Developer contact**: your Gmail
4. Click **Save and Continue** (skip Scopes and Test Users for now)

---

### Step 4 — Create OAuth 2.0 Client ID

1. Left menu → **"APIs & Services"** → **"Credentials"**
2. Click **"+ Create Credentials"** → **"OAuth client ID"**
3. Application type: **Web application**
4. Name: `PlantDiseaseWebClient`
5. Under **Authorized JavaScript origins**, add:
   ```
   http://localhost:3000
   http://localhost:8080
   ```
6. Click **Create**
7. **COPY the Client ID** — it looks like:
   ```
   123456789012-abcdefghijklmnop.apps.googleusercontent.com
   ```

---

### Step 5 — Update application.properties

Open `c:\pbl_project\nursery-expert\src\main\resources\application.properties` and replace:
```properties
app.google.client-id=YOUR_GOOGLE_CLIENT_ID_HERE
```
with your actual Client ID:
```properties
app.google.client-id=123456789012-abcdefghijklmnop.apps.googleusercontent.com
```

---

### Step 6 — Get a Google ID Token for Testing

The easiest way to get a real Google `id_token` for Postman testing:

1. Open this URL in your browser (replace `YOUR_CLIENT_ID`):
```
https://accounts.google.com/o/oauth2/v2/auth?client_id=YOUR_CLIENT_ID&redirect_uri=http://localhost&response_type=id_token&scope=openid%20email%20profile&nonce=test123
```
2. Log in with Google
3. You'll be redirected to `http://localhost/#id_token=eyJhbG...`
4. Copy the `id_token` value from the URL

> **Alternative**: Use the [Google OAuth Playground](https://developers.google.com/oauthplayground/) to get a token.

---

## 3. Start the Servers

### Terminal 1 — FastAPI ML Service
```powershell
cd c:\pbl_project\plantdisease
uvicorn api:app --reload --port 8000
```
✅ You should see: `Uvicorn running on http://127.0.0.1:8000`

Verify it works:
```
GET http://127.0.0.1:8000/
```
Expected: `{"message": "Plant Disease Detection API is running"}`

---

### Terminal 2 — Spring Boot API
```powershell
cd c:\pbl_project\nursery-expert
.\gradlew bootRun
```
✅ You should see: `Started NurseryExpertApplication`

On first startup you'll see logs like:
```
Default admin user created: admin@nurseryexpert.com / Admin@12345
Disease table seeded with 38 entries
```

Spring Boot runs on: `http://localhost:8080`

---

## 4. Postman Environment Setup

### Create a Postman Environment

1. In Postman, click **Environments** (left sidebar) → **"+"**
2. Name it: `Plant Disease - Local`
3. Add these variables:

| Variable | Initial Value | Current Value |
|----------|--------------|---------------|
| `base_url` | `http://localhost:8080` | `http://localhost:8080` |
| `worker_token` | *(empty)* | *(will be set after login)* |
| `admin_token` | *(empty)* | *(will be set after admin login)* |
| `diagnosis_id` | *(empty)* | *(will be set after creating diagnosis)* |
| `plant_id` | `1` | `1` |
| `section_id` | `1` | `1` |

4. Click **Save**
5. Select this environment from the dropdown (top-right of Postman)

---

### Set Up Auto-Token Capture (Recommended)

For the Login/Signup requests, add this script in the **Tests** tab to auto-save the JWT:

```javascript
// Paste this in the "Tests" tab of Signup and Login requests
var jsonData = pm.response.json();
if (jsonData.success && jsonData.data && jsonData.data.token) {
    // Use admin_token for admin, worker_token for workers
    pm.environment.set("worker_token", jsonData.data.token);
    console.log("Token saved:", jsonData.data.token.substring(0, 30) + "...");
}
```

---

## 5. Auth APIs

### 📌 5.1 — Register a Worker Account

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/auth/signup` |
| Content-Type | `application/json` |

**Body (raw JSON):**
```json
{
    "name": "Piyush Kumar",
    "email": "piyush@farm.com",
    "password": "MyPass@123"
}
```

**Expected Response (200 OK):**
```json
{
    "success": true,
    "message": "Account created successfully",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJwaXl1c2hAZmFybS5jb20...",
        "tokenType": "Bearer",
        "userId": 2,
        "name": "Piyush Kumar",
        "email": "piyush@farm.com",
        "role": "WORKER"
    },
    "timestamp": "2025-04-27T21:45:00"
}
```

**Tests tab** — paste the auto-token script above.

---

### 📌 5.2 — Login as Admin

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/auth/login` |
| Content-Type | `application/json` |

**Body:**
```json
{
    "email": "admin@nurseryexpert.com",
    "password": "Admin@12345"
}
```

**Expected Response:**
```json
{
    "success": true,
    "message": "Login successful",
    "data": {
        "token": "eyJhbGci...",
        "tokenType": "Bearer",
        "userId": 1,
        "name": "System Admin",
        "email": "admin@nurseryexpert.com",
        "role": "ADMIN"
    },
    "timestamp": "..."
}
```

**Tests tab — save admin token:**
```javascript
var jsonData = pm.response.json();
if (jsonData.success) {
    pm.environment.set("admin_token", jsonData.data.token);
    console.log("Admin token saved!");
}
```

---

### 📌 5.3 — Login as Worker

Same as above, but with worker credentials:
```json
{
    "email": "piyush@farm.com",
    "password": "MyPass@123"
}
```
**Tests tab — save worker token:**
```javascript
var jsonData = pm.response.json();
if (jsonData.success) {
    pm.environment.set("worker_token", jsonData.data.token);
}
```

---

### 📌 5.4 — Google OAuth Login (Optional)

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/auth/google` |
| Content-Type | `application/json` |

**Body:**
```json
{
    "idToken": "eyJhbGciOiJSUzI1NiIsI..."
}
```
> Paste the `id_token` you got from the Google OAuth URL in Section 2, Step 6.

**Expected Response:** Same as login — returns JWT token.

---

### 📌 5.5 — Validation Error Test

Send signup with a bad email to verify validation works:
```json
{
    "name": "A",
    "email": "not-an-email",
    "password": "short"
}
```

**Expected Response (400):**
```json
{
    "success": false,
    "message": "Validation error",
    "errors": {
        "name": "Name must be between 2 and 100 characters",
        "email": "Email must be a valid email address",
        "password": "Password must be at least 8 characters"
    },
    "timestamp": "..."
}
```

---

## 6. Diagnosis Flow

> ⚠️ **Before testing diagnosis APIs:**
> 1. You need at least one Section and one PlantInventory row in the database.
> 2. See Section 8 to create them first, OR use the SQL inserts below.

### Quick DB Seed (run in pgAdmin):
```sql
-- Create a section
INSERT INTO sections (name, description) VALUES ('Section-1A', 'Main greenhouse section');

-- The plant_inventory table needs a plant_type_id; create a plant type first
-- For now, insert a minimal inventory row (plant_type_id is nullable in some configs)
INSERT INTO plant_inventory (age_in_days, quantity, arrival_date, section_id)
VALUES (30, 50, NOW(), 1);
```
Note the returned IDs (usually `section_id=1`, `plant_id=1`).

---

### 📌 6.1 — Create Diagnosis (Upload Image)

> This is a **multipart/form-data** request — NOT JSON.

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/diagnoses` |
| Authorization | Bearer `{{worker_token}}` |
| Content-Type | `multipart/form-data` *(set automatically by Postman)* |

**Body — select `form-data`:**

| Key | Type | Value |
|-----|------|-------|
| `file` | **File** | Click → select a plant disease image (jpg/png) |
| `plantId` | Text | `1` |
| `sectionId` | Text | `1` |

> **⚠️ Important**: Change `file` key type to **File** (click the dropdown on the right of the key field in Postman).

**Setting Authorization:**
1. Click **Auth** tab
2. Type: **Bearer Token**
3. Token: `{{worker_token}}`

**Expected Response (200 OK):**
```json
{
    "success": true,
    "message": "Diagnosis created successfully",
    "data": {
        "diagnosisId": 1,
        "diseaseName": "Tomato___Early_blight",
        "confidenceScore": 94.73,
        "top3Predictions": "[{\"disease\":\"Tomato___Early_blight\",\"confidence\":94.73},{\"disease\":\"Tomato___Late_blight\",\"confidence\":3.21},{\"disease\":\"Tomato___healthy\",\"confidence\":1.06}]",
        "status": "PENDING_REVIEW",
        "createdAt": "2025-04-27T22:00:00",
        "detectedByUserId": 2,
        "detectedByName": "Piyush Kumar",
        "plantId": 1,
        "sectionId": 1,
        "sectionName": "Section-1A",
        "imageUrls": ["/files/a1b2c3d4_plant_image.jpg"],
        "treatmentPlan": {
            "planId": 1,
            "remedyText": "Apply chlorothalonil or mancozeb every 7-10 days. Mulch soil to prevent spore splash. Remove lower infected leaves.",
            "status": "PENDING_REVIEW"
        }
    },
    "timestamp": "..."
}
```

**Tests tab — save diagnosis ID:**
```javascript
var jsonData = pm.response.json();
if (jsonData.success) {
    pm.environment.set("diagnosis_id", jsonData.data.diagnosisId);
    console.log("Diagnosis ID saved:", jsonData.data.diagnosisId);
}
```

---

### 📌 6.2 — Get All Diagnoses (Worker sees own, Admin sees all)

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/diagnoses` |
| Authorization | Bearer `{{worker_token}}` or `{{admin_token}}` |

**Expected Response:**
```json
{
    "success": true,
    "message": "Diagnoses retrieved",
    "data": [
        {
            "diagnosisId": 1,
            "diseaseName": "Tomato___Early_blight",
            "confidenceScore": 94.73,
            "status": "PENDING_REVIEW",
            ...
        }
    ],
    "timestamp": "..."
}
```

---

### 📌 6.3 — Get Single Diagnosis by ID

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/diagnoses/{{diagnosis_id}}` |
| Authorization | Bearer `{{worker_token}}` |

---

## 7. Admin Actions

> ⚠️ **These APIs require ADMIN role** — use `{{admin_token}}`.
> If you use `{{worker_token}}` you will get:
> ```json
> { "success": false, "message": "You do not have permission to perform this action" }
> ```

---

### 📌 7.1 — Approve a Diagnosis

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/diagnoses/{{diagnosis_id}}/approve` |
| Authorization | Bearer `{{admin_token}}` |
| Content-Type | `application/json` |

**Body — Approve:**
```json
{
    "adminNotes": "Verified on site. Early blight confirmed. Apply remedy immediately.",
    "editedRemedy": null,
    "reject": false
}
```

**Body — Approve with edited remedy:**
```json
{
    "adminNotes": "Use organic alternative.",
    "editedRemedy": "Apply neem oil spray every 5 days. Remove infected leaves. Ensure good drainage.",
    "reject": false
}
```

**Body — Reject:**
```json
{
    "adminNotes": "Image quality too low. Please re-upload a clearer image.",
    "editedRemedy": null,
    "reject": true
}
```

**Expected Response (Approved):**
```json
{
    "success": true,
    "message": "Diagnosis approved",
    "data": {
        "diagnosisId": 1,
        "status": "APPROVED",
        "treatmentPlan": {
            "planId": 1,
            "remedyText": "Apply chlorothalonil or mancozeb every 7-10 days...",
            "adminNotes": "Verified on site...",
            "status": "APPROVED",
            "approvedAt": "2025-04-27T22:15:00",
            "approvedByName": "System Admin"
        }
    },
    "timestamp": "..."
}
```

---

### 📌 7.2 — Assign Task to Worker

> ⚠️ **Diagnosis must be APPROVED first** (run 7.1 before this).

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/diagnoses/{{diagnosis_id}}/assign` |
| Authorization | Bearer `{{admin_token}}` |
| Content-Type | `application/json` |

**Body:**
```json
{
    "workerId": 2,
    "action": "Apply fungicide",
    "description": "Spray Mancozeb solution on all infected tomato plants in Section-1A. Wear protective gear.",
    "scheduledTime": "2025-04-28T08:00:00"
}
```

> **Find workerId**: Check the `users` table in pgAdmin, or use the userId from the signup response.

**Expected Response:**
```json
{
    "success": true,
    "message": "Task assigned successfully",
    "data": {
        "diagnosisId": 1,
        "status": "APPROVED",
        "treatmentPlan": {
            "planId": 1,
            "tasks": [
                {
                    "taskId": 1,
                    "action": "Apply fungicide",
                    "description": "Spray Mancozeb solution...",
                    "status": "PENDING",
                    "scheduledTime": "2025-04-28T08:00:00",
                    "assignedToName": "Piyush Kumar"
                }
            ]
        }
    },
    "timestamp": "..."
}
```

**Error — Diagnosis not approved yet (400):**
```json
{
    "success": false,
    "message": "Cannot assign tasks to a diagnosis that has not been approved",
    "timestamp": "..."
}
```

---

## 8. Plants / Sections / Inventory

### 📌 8.1 — Create a Section

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/sections?name=Greenhouse-A&description=Main growing area` |
| Authorization | Bearer `{{worker_token}}` or `{{admin_token}}` |

> No body needed — uses query parameters.

**Expected Response:**
```json
{
    "success": true,
    "message": "Section created",
    "data": {
        "sectionId": 1,
        "name": "Greenhouse-A",
        "description": "Main growing area"
    },
    "timestamp": "..."
}
```

---

### 📌 8.2 — Get All Sections

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/sections` |
| Authorization | Bearer `{{worker_token}}` |

---

### 📌 8.3 — Update a Section

| Field | Value |
|-------|-------|
| Method | `PUT` |
| URL | `{{base_url}}/api/sections/1?name=Greenhouse-A-Updated&description=Updated description` |
| Authorization | Bearer `{{admin_token}}` |

---

### 📌 8.4 — Delete a Section

| Field | Value |
|-------|-------|
| Method | `DELETE` |
| URL | `{{base_url}}/api/sections/1` |
| Authorization | Bearer `{{admin_token}}` |

---

### 📌 8.5 — Get All Plant Inventory

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/plant-inventory` |
| Authorization | Bearer `{{worker_token}}` |

---

### 📌 8.6 — Add Plant to Inventory

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `{{base_url}}/api/plant-inventory` |
| Authorization | Bearer `{{admin_token}}` |
| Content-Type | `application/json` |

**Body:**
```json
{
    "ageInDays": 30,
    "quantity": 100
}
```

---

## 9. Dashboard APIs

> ⚠️ **ADMIN role required** for all dashboard endpoints.

### 📌 9.1 — Summary Statistics

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/dashboard/summary` |
| Authorization | Bearer `{{admin_token}}` |

**Expected Response:**
```json
{
    "success": true,
    "message": "Dashboard summary",
    "data": {
        "totalDiagnoses": 5,
        "pendingApprovals": 2,
        "approvedDiagnoses": 3,
        "totalActiveTasks": 4,
        "completedTasks": 1,
        "totalPlants": 150,
        "totalSections": 3,
        "totalUsers": 5
    },
    "timestamp": "..."
}
```

---

### 📌 9.2 — Disease Trends (All-time)

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/dashboard/disease-trends` |
| Authorization | Bearer `{{admin_token}}` |

**Expected Response:**
```json
{
    "success": true,
    "message": "Disease trends",
    "data": [
        { "diseaseName": "Tomato___Early_blight", "count": 12, "period": "all-time" },
        { "diseaseName": "Apple___Apple_scab",    "count": 7,  "period": "all-time" },
        { "diseaseName": "Potato___Late_blight",  "count": 5,  "period": "all-time" }
    ],
    "timestamp": "..."
}
```

---

### 📌 9.3 — Monthly Disease Trends

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `{{base_url}}/api/dashboard/disease-trends/monthly` |
| Authorization | Bearer `{{admin_token}}` |

---

## 10. File Serving

### 📌 10.1 — View Uploaded Image

After creating a diagnosis, copy the image URL from the `imageUrls` field (e.g., `/files/uuid_image.jpg`):

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `http://localhost:8080/files/a1b2c3d4_plant_image.jpg` |
| Authorization | *(None — this endpoint is public)* |

✅ The image should render directly in Postman's response panel.

---

## 11. Common Errors & Fixes

| Error | Cause | Fix |
|-------|-------|-----|
| `401 Authentication required. Please provide a valid JWT token.` | Missing or expired token | Re-login to get a fresh token. Copy from login response and set in Auth tab. |
| `403 You do not have permission...` | Using a WORKER token on an ADMIN endpoint | Switch to `{{admin_token}}` |
| `400 An account with this email already exists` | Email already registered | Use a different email or delete the user from `users` table |
| `400 The AI model service is currently unavailable` | FastAPI is not running | Start FastAPI: `uvicorn api:app --reload --port 8000` |
| `400 Cannot assign tasks to a diagnosis that has not been approved` | Diagnosis is still PENDING_REVIEW | Call `/approve` first |
| `404 PlantInventory not found with id: 1` | No plant inventory rows in DB | Run the SQL seed from Section 6, or create via `/api/plant-inventory` |
| `Could not verify Google token` | Audience mismatch or expired token | Get a fresh Google `id_token` — they expire in 1 hour |
| Connection refused on port 8080 | Spring Boot is not running | Run `.\gradlew bootRun` |
| Connection refused on port 8000 | FastAPI is not running | Run `uvicorn api:app --reload --port 8000` |
| `Compilation error` on bootRun | Code issue | Run `.\gradlew compileJava` to see the error |

---

## 12. Recommended Testing Order

Run the APIs in this exact order for a smooth end-to-end test:

```
1. POST /api/auth/signup           → Create worker account
2. POST /api/auth/login (admin)    → Get admin token
3. POST /api/auth/login (worker)   → Get worker token
4. POST /api/sections              → Create "Greenhouse-A"
5. POST /api/plant-inventory       → Add a plant row
6. POST /api/diagnoses             → Upload image (uses worker token)
7. GET  /api/diagnoses             → List (worker sees own)
8. GET  /api/diagnoses/{id}        → View details
9. GET  /api/dashboard/summary     → Admin check pending count
10. POST /api/diagnoses/{id}/approve  → Admin approves
11. POST /api/diagnoses/{id}/assign   → Admin assigns task to worker
12. GET  /api/dashboard/disease-trends → View trends
```

---

## 13. Quick Postman Collection Setup

Create a collection called **"Plant Disease System"** and add folders:

```
📁 Plant Disease System
  📂 Auth
    • POST Signup
    • POST Login (Admin)
    • POST Login (Worker)
    • POST Google Login
  📂 Diagnosis
    • POST Create Diagnosis
    • GET All Diagnoses
    • GET Diagnosis by ID
  📂 Admin Actions
    • POST Approve Diagnosis
    • POST Reject Diagnosis
    • POST Assign Task
  📂 Sections
    • GET All Sections
    • POST Create Section
    • PUT Update Section
    • DELETE Section
  📂 Plant Inventory
    • GET All Plants
    • POST Add Plant
    • GET Plant by ID
    • DELETE Plant
  📂 Dashboard (Admin)
    • GET Summary
    • GET Disease Trends
    • GET Monthly Trends
  📂 Files
    • GET Serve Image
```

---

## 14. JWT Token Notes

- Tokens expire after **24 hours** (`app.jwt.expiration-ms=86400000`)
- When a token expires, you get `401 Authentication required`
- Simply re-login to get a fresh token
- Tokens are stored in `{{worker_token}}` and `{{admin_token}}` variables

---

## 15. Database Verification Queries

Run these in **pgAdmin** (Query Tool) to verify data after API calls:

```sql
-- See all users
SELECT user_id, name, email, role, is_active FROM users;

-- See all diagnoses with status
SELECT diagnosis_id, disease_name, confidence_score, status, created_at FROM diagnosis;

-- See treatment plans
SELECT plan_id, status, remedy_text, approved_at FROM treatment_plans;

-- See assigned tasks
SELECT t.task_id, t.action, t.status, u.name as assigned_to
FROM treatment_task t
JOIN users u ON t.assigned_to = u.user_id;

-- See disease table (seeded at startup)
SELECT disease_id, name, remedy FROM disease ORDER BY name;

-- See uploaded images
SELECT image_id, image_url, diagnosis_id FROM diagnosis_image;
```
