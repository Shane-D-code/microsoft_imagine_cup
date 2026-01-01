@echo off
REM SenseSafe Backend Startup Script for Windows
REM This script sets up and starts the FastAPI backend

echo 🚀 Starting SenseSafe Backend...
echo.

REM Check if virtual environment exists
if not exist "venv" (
    echo 📦 Creating virtual environment...
    python -m venv venv
)

REM Activate virtual environment
echo 🔧 Activating virtual environment...
call venv\Scripts\activate.bat

REM Install dependencies
echo 📥 Installing dependencies...
pip install -r requirements.txt

REM Check if .env exists
if not exist ".env" (
    echo ⚠️  No .env file found. Creating from .env.example...
    copy .env.example .env
    echo ⚠️  IMPORTANT: Edit .env file with your database credentials!
    echo.
)

REM Run database migrations
echo 🗄️  Running database migrations...
alembic upgrade head

REM Get local IP address
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4 Address"') do set LOCAL_IP=%%a
set LOCAL_IP=%LOCAL_IP:~1%

echo.
echo ✅ Backend setup complete!
echo.
echo 📡 Starting FastAPI server...
echo    • Local: http://localhost:8000
echo    • Network: http://%LOCAL_IP%:8000
echo    • Docs: http://localhost:8000/docs
echo.
echo 🔐 Default Admin Credentials:
echo    • Email: admin@sensesafe.com
echo    • Password: admin123
echo.
echo 📱 For Android App, update RetrofitClient.kt with:
echo    private const val BASE_URL = "http://%LOCAL_IP%:8000/"
echo.
echo 🌐 For Web Dashboard, set environment variable:
echo    VITE_API_URL=http://localhost:8000
echo.

REM Start the server
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
