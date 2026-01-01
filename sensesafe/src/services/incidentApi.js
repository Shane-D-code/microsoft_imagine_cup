// Incident reporting API service for SenseSafe backend
// This handles incident reports from the Android app

import express from 'express';
import cors from 'cors';
import { v4 as uuidv4 } from 'uuid';
import os from 'os';

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(express.json());

// In-memory storage for incidents (replace with database in production)
let incidents = [];

// Get local IP address for display
function getLocalIPAddress() {
  const nets = os.networkInterfaces();
  
  for (const name of Object.keys(nets)) {
    for (const net of nets[name]) {
      // Skip internal (loopback) and non-IPv4 addresses
      if (net.family === 'IPv4' && !net.internal) {
        return net.address;
      }
    }
  }
  return 'localhost';
}

/**
 * POST /api/incidents/report
 * Report a new incident from the mobile app
 */
app.post('/api/incidents/report', async (req, res) => {
  try {
    const {
      id,
      type,
      description,
      latitude,
      longitude,
      severity,
      mediaUri,
      isAnonymous,
      timestamp,
      deviceId
    } = req.body;

    // Validate required fields
    if (!type || !description || !latitude || !longitude || !deviceId) {
      return res.status(400).json({
        success: false,
        message: 'Missing required fields: type, description, latitude, longitude, deviceId'
      });
    }

    // Validate coordinates
    if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
      return res.status(400).json({
        success: false,
        message: 'Invalid coordinates'
      });
    }

    // Create incident record
    const incident = {
      id: id || uuidv4(),
      type,
      description: description.substring(0, 500), // Limit description length
      latitude: parseFloat(latitude),
      longitude: parseFloat(longitude),
      severity: severity || 'Medium',
      mediaUri: mediaUri || null,
      isAnonymous: isAnonymous !== false, // Default to true
      timestamp: timestamp || Date.now(),
      deviceId,
      status: 'Pending',
      createdAt: new Date().toISOString(),
      riskScore: calculateRiskScore(severity, type),
      riskLevel: calculateRiskLevel(severity, type)
    };

    // Store incident (in production, save to database)
    incidents.push(incident);

    // Log incident for monitoring
    console.log('📋 New incident reported:', {
      id: incident.id,
      type: incident.type,
      severity: incident.severity,
      location: `${incident.latitude}, ${incident.longitude}`,
      anonymous: incident.isAnonymous,
      deviceId: incident.deviceId
    });

    // TODO: In production, implement:
    // 1. Save to Cosmos DB
    // 2. Send notification to admin dashboard via SignalR
    // 3. Trigger risk assessment via Azure ML
    // 4. Send push notifications to nearby responders
    // 5. Log to Azure Monitor for analytics

    // Simulate processing delay
    await new Promise(resolve => setTimeout(resolve, 500));

    // Return success response
    res.status(201).json({
      success: true,
      incidentId: incident.id,
      message: 'Incident reported successfully',
      timestamp: incident.createdAt,
      status: incident.status
    });

  } catch (error) {
    console.error('Error reporting incident:', error);
    res.status(500).json({
      success: false,
      message: 'Internal server error',
      error: process.env.NODE_ENV === 'development' ? error.message : undefined
    });
  }
});

/**
 * GET /api/incidents
 * Get all incidents for admin dashboard
 */
app.get('/api/incidents', async (req, res) => {
  try {
    const { status, severity, limit = 50, offset = 0 } = req.query;

    let filteredIncidents = [...incidents];

    // Apply filters
    if (status) {
      filteredIncidents = filteredIncidents.filter(incident => 
        incident.status.toLowerCase() === status.toLowerCase()
      );
    }

    if (severity) {
      filteredIncidents = filteredIncidents.filter(incident => 
        incident.severity.toLowerCase() === severity.toLowerCase()
      );
    }

    // Sort by timestamp (newest first)
    filteredIncidents.sort((a, b) => b.timestamp - a.timestamp);

    // Apply pagination
    const paginatedIncidents = filteredIncidents.slice(
      parseInt(offset), 
      parseInt(offset) + parseInt(limit)
    );

    res.json({
      success: true,
      incidents: paginatedIncidents,
      total: filteredIncidents.length,
      limit: parseInt(limit),
      offset: parseInt(offset)
    });

  } catch (error) {
    console.error('Error fetching incidents:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch incidents'
    });
  }
});

/**
 * GET /api/incidents/stats
 * Get incident statistics for dashboard
 */
app.get('/api/incidents/stats', async (req, res) => {
  try {
    const stats = {
      total: incidents.length,
      pending: incidents.filter(inc => inc.status === 'Pending').length,
      inProgress: incidents.filter(inc => inc.status === 'In Progress').length,
      resolved: incidents.filter(inc => inc.status === 'Resolved').length,
      dismissed: incidents.filter(inc => inc.status === 'Dismissed').length,
      byType: {},
      bySeverity: {},
      last24Hours: 0
    };

    // Count by type
    incidents.forEach(incident => {
      stats.byType[incident.type] = (stats.byType[incident.type] || 0) + 1;
    });

    // Count by severity
    incidents.forEach(incident => {
      stats.bySeverity[incident.severity] = (stats.bySeverity[incident.severity] || 0) + 1;
    });

    // Count incidents in last 24 hours
    const yesterday = Date.now() - (24 * 60 * 60 * 1000);
    stats.last24Hours = incidents.filter(inc => inc.timestamp > yesterday).length;

    res.json({
      success: true,
      stats
    });

  } catch (error) {
    console.error('Error fetching incident stats:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch incident statistics'
    });
  }
});

/**
 * GET /api/incidents/:id
 * Get specific incident by ID
 */
app.get('/api/incidents/:id', async (req, res) => {
  try {
    const { id } = req.params;
    const incident = incidents.find(inc => inc.id === id);

    if (!incident) {
      return res.status(404).json({
        success: false,
        message: 'Incident not found'
      });
    }

    res.json({
      success: true,
      incident
    });

  } catch (error) {
    console.error('Error fetching incident:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch incident'
    });
  }
});

/**
 * PATCH /api/incidents/:id/status
 * Update incident status (for admin dashboard)
 */
app.patch('/api/incidents/:id/status', async (req, res) => {
  try {
    const { id } = req.params;
    const { status, notes } = req.body;

    const validStatuses = ['Pending', 'In Progress', 'Resolved', 'Dismissed'];
    if (!validStatuses.includes(status)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid status. Must be one of: ' + validStatuses.join(', ')
      });
    }

    const incidentIndex = incidents.findIndex(inc => inc.id === id);
    if (incidentIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Incident not found'
      });
    }

    // Update incident
    incidents[incidentIndex] = {
      ...incidents[incidentIndex],
      status,
      notes: notes || incidents[incidentIndex].notes,
      updatedAt: new Date().toISOString()
    };

    console.log(`📝 Incident ${id} status updated to: ${status}`);

    res.json({
      success: true,
      message: 'Incident status updated',
      incident: incidents[incidentIndex]
    });

  } catch (error) {
    console.error('Error updating incident status:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to update incident status'
    });
  }
});

// Health check endpoint
app.get('/api/health', (req, res) => {
  res.json({
    status: 'OK',
    timestamp: new Date().toISOString(),
    service: 'SenseSafe Incident API',
    version: '1.0.0'
  });
});

// Helper functions
function calculateRiskScore(severity, type) {
  let baseScore = 50;
  
  // Adjust based on severity
  switch (severity?.toLowerCase()) {
    case 'high':
      baseScore += 30;
      break;
    case 'medium':
      baseScore += 15;
      break;
    case 'low':
      baseScore += 5;
      break;
  }
  
  // Adjust based on type
  switch (type?.toLowerCase()) {
    case 'medical emergency':
      baseScore += 25;
      break;
    case 'safety threat':
      baseScore += 20;
      break;
    case 'accessibility issue':
      baseScore += 10;
      break;
  }
  
  return Math.min(100, Math.max(0, baseScore));
}

function calculateRiskLevel(severity, type) {
  const score = calculateRiskScore(severity, type);
  
  if (score >= 80) return 'Critical';
  if (score >= 60) return 'High';
  if (score >= 40) return 'Medium';
  return 'Low';
}

// Start server - CRITICAL: Listen on 0.0.0.0 to accept connections from all network interfaces
// This allows the Android app on the same WiFi network to connect
app.listen(PORT, '0.0.0.0', () => {
  const localIP = getLocalIPAddress();
  
  console.log(`🚀 SenseSafe Incident API server running on port ${PORT}`);
  console.log(`\n📡 Server is accessible from:`);
  console.log(`   • Localhost: http://localhost:${PORT}`);
  console.log(`   • Local Network: http://${localIP}:${PORT}`);
  console.log(`   • All Interfaces: http://0.0.0.0:${PORT}`);
  console.log(`\n📱 For Android App:`);
  console.log(`   • Physical Device (same WiFi): http://${localIP}:${PORT}/`);
  console.log(`   • Android Emulator: http://10.0.2.2:${PORT}/`);
  console.log(`\n📋 API Endpoints:`);
  console.log(`   • POST /api/incidents/report - Report incident`);
  console.log(`   • GET  /api/incidents - Get all incidents`);
  console.log(`   • GET  /api/incidents/stats - Get statistics`);
  console.log(`   • GET  /api/health - Health check`);
  console.log(`\n⚠️  IMPORTANT: Update RetrofitClient.kt with: http://${localIP}:${PORT}/`);
  console.log(`\n✅ Server ready to accept connections from Android app!`);
});

export default app;