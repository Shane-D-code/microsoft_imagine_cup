# SenseSafe - Personal Safety & Accessibility Ecosystem

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org/)
[![Node.js](https://img.shields.io/badge/Backend-Node.js-green.svg)](https://nodejs.org/)
[![React](https://img.shields.io/badge/Dashboard-React-blue.svg)](https://reactjs.org/)

A comprehensive safety and accessibility application designed to help vulnerable populations during emergencies and disasters.

## 🎯 Project Overview

SenseSafe is a mobile-first safety ecosystem that enables users to:
- Report incidents and emergencies in real-time
- Access location-based safety information
- Receive disaster alerts with accessibility support
- Navigate safely with visual and audio guidance
- Connect with emergency responders

### Key Features

- **Report Incident**: Submit safety threats, medical emergencies, and accessibility issues
- **SOS Alerts**: Quick emergency notifications with location tracking
- **Accessibility Support**: TTS, haptic feedback, and high-contrast UI for users with disabilities
- **Real-time Monitoring**: Backend API for incident tracking and response
- **Admin Dashboard**: React-based dashboard for monitoring and managing incidents

## 🏗️ Architecture

### Android App
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Clean Architecture
- **Networking**: Retrofit + OkHttp
- **Location**: Google Play Services Location
- **ML**: ML Kit for text recognition

### Backend
- **Runtime**: Node.js
- **Framework**: Express.js
- **API**: RESTful endpoints
- **Storage**: In-memory (prototype) → Database (production)

### Admin Dashboard
- **Framework**: React 18
- **Routing**: React Router DOM
- **Icons**: Lucide React
- **Build Tool**: Vite

## 🚀 Getting Started

### Prerequisites

- Android Studio (latest version)
- Node.js (v14 or higher)
- Android device or emulator (API 26+)
- Git

### Backend Setup

1. Navigate to the backend directory:
```bash
cd sensesafe
```

2. Install dependencies:
```bash
npm install express cors uuid
```

3. Start the server:
```bash
node src/services/incidentApi.js
```

The server will start on `http://localhost:3000` and display your local IP address.

### Android App Setup

1. Open the project in Android Studio

2. Update the IP address in `RetrofitClient.kt`:
```kotlin
private const val BASE_URL = "http://YOUR_IP_ADDRESS:3000/"
```
Replace `YOUR_IP_ADDRESS` with the IP shown by the backend server.

3. Update `network_security_config.xml`:
```xml
<domain includeSubdomains="true">YOUR_IP_ADDRESS</domain>
```

4. Build and run:
```
Build > Clean Project
Build > Rebuild Project
Run on device/emulator
```

## 📱 Features Implemented

### Report Incident
- ✅ Material 3 UI design
- ✅ Form validation
- ✅ Location services integration
- ✅ Incident type selection (Safety Threat, Medical Emergency, Accessibility Issue, Other)
- ✅ Severity levels (Low, Medium, High)
- ✅ Anonymous reporting option
- ✅ Real-time feedback with TTS and haptic
- ✅ Network error handling

### Backend API
- ✅ POST `/api/incidents/report` - Report new incident
- ✅ GET `/api/incidents` - Get all incidents
- ✅ GET `/api/incidents/stats` - Get statistics
- ✅ GET `/api/incidents/:id` - Get specific incident
- ✅ PATCH `/api/incidents/:id/status` - Update incident status
- ✅ GET `/api/health` - Health check

## 🔧 Configuration

### Network Security

The app uses HTTP for local development. The network security configuration allows cleartext traffic for:
- Local development IP (e.g., 192.168.0.130)
- Android emulator (10.0.2.2)
- Localhost (127.0.0.1)

**Important**: Remove cleartext traffic allowance before production deployment.

### Build Variants

- **Debug**: HTTP with logging enabled
- **Release**: HTTPS with logging disabled (production-ready)

## 📚 Documentation

- `EVERYTHING_VERIFIED.md` - Complete implementation verification
- `FINAL_STATUS.txt` - Current system status
- `TODO.md` - Project roadmap and pending tasks

## 🧪 Testing

### Backend Testing
```powershell
# Health check
Invoke-RestMethod -Uri "http://localhost:3000/api/health"

# Get incidents
Invoke-RestMethod -Uri "http://localhost:3000/api/incidents"

# Get statistics
Invoke-RestMethod -Uri "http://localhost:3000/api/incidents/stats"
```

### Android Testing
1. Run unit tests: `./gradlew test`
2. Run instrumented tests: `./gradlew connectedAndroidTest`
3. Manual testing: Use the Report Incident feature

## 🔐 Security Considerations

### Development
- HTTP allowed for local testing only
- Domain-specific cleartext allowlist
- Same network requirement

### Production
- Must use HTTPS
- Remove cleartext traffic allowance
- Implement SSL certificate pinning
- Use proper authentication
- Deploy to secure cloud platform

## 🛠️ Troubleshooting

### "CLEARTEXT communication not permitted"
- Verify `network_security_config.xml` exists
- Check IP address matches in config and RetrofitClient
- Rebuild the app after changes

### "Failed to connect"
- Ensure backend server is running
- Verify device is on same WiFi as computer
- Check firewall settings
- Confirm IP address is correct

### Build Errors
- Clean and rebuild project
- Sync Gradle files
- Invalidate caches and restart

## 📈 Project Status

**Current Phase**: Prototype/Development  
**Status**: ✅ Core features implemented and tested  
**Next Steps**: Production deployment with HTTPS

### Completed
- ✅ Report Incident feature
- ✅ Backend API server
- ✅ Network configuration
- ✅ Accessibility features
- ✅ Documentation

### In Progress
- ⏳ Admin dashboard integration
- ⏳ Production deployment
- ⏳ HTTPS implementation

### Planned
- 📋 Real-time notifications
- 📋 Media upload support
- 📋 Offline mode with sync
- 📋 Azure cloud deployment

## 👥 Team

Microsoft Imagine Cup 2026 Project

## 📄 License

[Add your license here]

## 🤝 Contributing

This is a competition project. Contributions are currently limited to team members.

## 📞 Support

For issues or questions, please check the documentation files or create an issue in this repository.

---

**Note**: This is a prototype for the Microsoft Imagine Cup. The application uses HTTP for local development. Production deployment will use HTTPS and proper security measures.