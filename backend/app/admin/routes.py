from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session
from uuid import UUID
from sqlalchemy import func

from app.db.database import get_db
from app.core.security import require_admin
from app.db.models import User, Incident, Alert, SOS, IncidentStatus, AlertSeverity, UserRole
from app.incidents.schemas import IncidentResponse, IncidentListResponse
from app.alerts.schemas import AlertResponse
from app.sos.schemas import SOSResponse, SOSListResponse
from app.admin.schemas import AlertCreate, IncidentUpdate, DashboardStats, UserResponse, UserListResponse


router = APIRouter(prefix="/api/admin", tags=["Admin"])


@router.get("/incidents", response_model=IncidentListResponse)
def get_all_incidents(
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    status_filter: str = Query(None),
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Get all incidents (admin only).
    
    Supports filtering and pagination:
    - **page**: Page number (default: 1)
    - **page_size**: Items per page (default: 20, max: 100)
    - **status_filter**: Filter by status (optional)
    
    Admin access required.
    """
    # Calculate offset
    offset = (page - 1) * page_size
    
    # Build query
    query = db.query(Incident)
    
    # Apply status filter if provided
    if status_filter:
        try:
            status_enum = IncidentStatus[status_filter]
            query = query.filter(Incident.status == status_enum)
        except KeyError:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail=f"Invalid status: {status_filter}"
            )
    
    total = query.count()
    incidents = query.order_by(Incident.created_at.desc()).offset(offset).limit(page_size).all()
    
    # TODO: Log admin action to Azure Application Insights
    # logger.info(f"Admin {admin_user.id} accessed incidents list")
    
    return IncidentListResponse(
        incidents=[IncidentResponse.from_orm(inc) for inc in incidents],
        total=total,
        page=page,
        page_size=page_size
    )


@router.patch("/incidents/{incident_id}/verify", response_model=IncidentResponse)
def verify_incident(
    incident_id: UUID,
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Verify an incident (admin only).
    
    Changes incident status to VERIFIED.
    Admin access required.
    """
    incident = db.query(Incident).filter(Incident.id == incident_id).first()
    
    if not incident:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Incident not found"
        )
    
    incident.status = IncidentStatus.VERIFIED
    db.commit()
    db.refresh(incident)
    
    # TODO: Log admin action
    # logger.info(f"Admin {admin_user.id} verified incident {incident_id}")
    
    return IncidentResponse.from_orm(incident)


@router.patch("/incidents/{incident_id}/resolve", response_model=IncidentResponse)
def resolve_incident(
    incident_id: UUID,
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Resolve an incident (admin only).
    
    Changes incident status to RESOLVED.
    Admin access required.
    """
    incident = db.query(Incident).filter(Incident.id == incident_id).first()
    
    if not incident:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Incident not found"
        )
    
    incident.status = IncidentStatus.RESOLVED
    db.commit()
    db.refresh(incident)
    
    # TODO: Log admin action
    # logger.info(f"Admin {admin_user.id} resolved incident {incident_id}")
    
    return IncidentResponse.from_orm(incident)


@router.patch("/incidents/{incident_id}", response_model=IncidentResponse)
def update_incident(
    incident_id: UUID,
    update_data: IncidentUpdate,
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Update incident details (admin only).
    
    Allows updating status, risk_score, and risk_level.
    Admin access required.
    """
    incident = db.query(Incident).filter(Incident.id == incident_id).first()
    
    if not incident:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Incident not found"
        )
    
    # Update fields if provided
    if update_data.status:
        incident.status = IncidentStatus[update_data.status]
    if update_data.risk_score is not None:
        incident.risk_score = update_data.risk_score
    if update_data.risk_level:
        incident.risk_level = update_data.risk_level
    
    db.commit()
    db.refresh(incident)
    
    return IncidentResponse.from_orm(incident)


@router.post("/alerts", response_model=AlertResponse, status_code=status.HTTP_201_CREATED)
def create_alert(
    alert_data: AlertCreate,
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Create a new disaster alert (admin only).
    
    - **title**: Alert title
    - **message**: Alert message
    - **severity**: LOW, MEDIUM, HIGH, or CRITICAL
    
    Admin access required.
    """
    new_alert = Alert(
        title=alert_data.title,
        message=alert_data.message,
        severity=AlertSeverity[alert_data.severity]
    )
    
    db.add(new_alert)
    db.commit()
    db.refresh(new_alert)
    
    # TODO: Send push notifications to all users
    # TODO: Log admin action
    
    return AlertResponse.from_orm(new_alert)


@router.get("/dashboard/stats", response_model=DashboardStats)
def get_dashboard_stats(
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Get dashboard statistics (admin only).
    
    Returns:
    - Total incidents, SOS alerts, users
    - Pending incidents count
    - Active SOS count
    - Recent activity counts
    
    Admin access required.
    """
    # Count incidents by status
    total_incidents = db.query(Incident).count()
    pending_incidents = db.query(Incident).filter(Incident.status == IncidentStatus.PENDING).count()
    verified_incidents = db.query(Incident).filter(Incident.status == IncidentStatus.VERIFIED).count()
    resolved_incidents = db.query(Incident).filter(Incident.status == IncidentStatus.RESOLVED).count()
    
    # Count SOS alerts
    total_sos = db.query(SOS).count()
    
    # Count users
    total_users = db.query(User).filter(User.role == UserRole.USER).count()
    total_admins = db.query(User).filter(User.role == UserRole.ADMIN).count()
    
    # Count alerts
    total_alerts = db.query(Alert).count()
    
    return DashboardStats(
        total_incidents=total_incidents,
        pending_incidents=pending_incidents,
        verified_incidents=verified_incidents,
        resolved_incidents=resolved_incidents,
        total_sos=total_sos,
        total_users=total_users,
        total_admins=total_admins,
        total_alerts=total_alerts
    )


@router.get("/sos", response_model=SOSListResponse)
def get_all_sos(
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Get all SOS alerts (admin only).
    
    Supports pagination:
    - **page**: Page number (default: 1)
    - **page_size**: Items per page (default: 20, max: 100)
    
    Admin access required.
    """
    offset = (page - 1) * page_size
    
    query = db.query(SOS)
    total = query.count()
    sos_alerts = query.order_by(SOS.created_at.desc()).offset(offset).limit(page_size).all()
    
    return SOSListResponse(
        sos_alerts=[SOSResponse.from_orm(sos) for sos in sos_alerts],
        total=total,
        page=page,
        page_size=page_size
    )


@router.get("/users", response_model=UserListResponse)
def get_all_users(
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    role_filter: str = Query(None),
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Get all users (admin only).
    
    Supports filtering and pagination:
    - **page**: Page number (default: 1)
    - **page_size**: Items per page (default: 20, max: 100)
    - **role_filter**: Filter by role (USER or ADMIN)
    
    Admin access required.
    """
    offset = (page - 1) * page_size
    
    query = db.query(User)
    
    # Apply role filter if provided
    if role_filter:
        try:
            role_enum = UserRole[role_filter]
            query = query.filter(User.role == role_enum)
        except KeyError:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail=f"Invalid role: {role_filter}"
            )
    
    total = query.count()
    users = query.order_by(User.created_at.desc()).offset(offset).limit(page_size).all()
    
    return UserListResponse(
        users=[UserResponse.from_orm(user) for user in users],
        total=total,
        page=page,
        page_size=page_size
    )


@router.patch("/incidents/{incident_id}/status", response_model=IncidentResponse)
def update_incident_status(
    incident_id: UUID,
    status_update: str = Query(..., pattern="^(PENDING|UNDER_REVIEW|VERIFIED|HELP_ASSIGNED|RESOLVED)$"),
    notes: str = Query(""),
    db: Session = Depends(get_db),
    admin_user: User = Depends(require_admin)
):
    """
    Update incident status (admin only).
    
    - **status_update**: New status (PENDING, UNDER_REVIEW, VERIFIED, HELP_ASSIGNED, RESOLVED)
    - **notes**: Optional notes about the status change
    
    Admin access required.
    """
    incident = db.query(Incident).filter(Incident.id == incident_id).first()
    
    if not incident:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Incident not found"
        )
    
    incident.status = IncidentStatus[status_update]
    db.commit()
    db.refresh(incident)
    
    return IncidentResponse.from_orm(incident)
