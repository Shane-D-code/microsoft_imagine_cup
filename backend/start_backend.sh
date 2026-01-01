#!/bin/bash
# SenseSafe Backend Startup Script
# This script sets up and starts the FastAPI backend

set -e

echo "🚀 Starting SenseSafe Backend..."
echo ""

# Check if virtual environment exists
if [ ! -d "venv" ]; then
    echo "📦 Creating virtual environment..."
    python3 -m venv venv
fi

# Activate virtual environment
echo "🔧 Activating virtual environment..."
source venv/bin/activate

# Install dependencies
echo "📥 Installing dependencies..."
pip install -r requirements.txt

# Check if .env exists
if [ ! -f ".env" ]; then
    echo "⚠️  No .env file found. Creating from .env.example..."
    cp .env.example .env
    echo "⚠️  IMPORTANT: Edit .env file with your database credentials!"
    echo ""
fi

# Check if database is configured
if grep -q "postgresql://user:password@localhost" .env; then
    echo "⚠️  WARNING: Default database credentials detected!"
    echo "   Please update .env with your PostgreSQL credentials"
    echo ""
fi

# Run database migrations
echo "🗄️  Running database migrations..."
alembic upgrade head || echo "⚠️  Migration failed. Make sure PostgreSQL is running and configured."

# Get local IP address
LOCAL_IP=$(hostname -I | awk '{print $1}')

echo ""
echo "✅ Backend setup complete!"
echo ""
echo "📡 Starting FastAPI server..."
echo "   • Local: http://localhost:8000"
echo "   • Network: http://${LOCAL_IP}:8000"
echo "   • Docs: http://localhost:8000/docs"
echo ""
echo "🔐 Default Admin Credentials:"
echo "   • Email: admin@sensesafe.com"
echo "   • Password: admin123"
echo ""
echo "📱 For Android App, update RetrofitClient.kt with:"
echo "   private const val BASE_URL = \"http://${LOCAL_IP}:8000/\""
echo ""
echo "🌐 For Web Dashboard, set environment variable:"
echo "   VITE_API_URL=http://localhost:8000"
echo ""

# Start the server
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
