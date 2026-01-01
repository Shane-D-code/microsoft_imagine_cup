from fastapi import APIRouter, Depends, status, Query
from sqlalchemy.orm import Session
from uuid import UUID

from app.db.database import get_db
from app.core.security import require_user
from app.db.models import User
from app.incidents.schemas import IncidentCreate, IncidentResponse, IncidentListResponse
from app.incidents.service import create_incident, get_user_incidents, get_incident_by_id


router = APIRouter(prefix="/api/incidents", tags=["Incidents"])


@router.post("", response_model=IncidentResponse, status_code=status.HTTP_201_CREATED)
def report_incident(
    incident_data: IncidentCreate,
    db: Session = Depends(get_db),
    current_user: User = Depends(require_user)
):
    """
    Report a new incident.
    
    - **type**: Type of incident (e.g., "Fire", "Flood", "Accident")
    - **description**: Detailed description of the incident
    - **lat**: Latitude coordinate
    - **lng**: Longitude coordinate
    - **image_url**: Optional URL to incident photo
    
    Returns the created incident with PENDING status.
    ML risk scoring will be added in future updates.
    """
    return create_incident(db, incident_data, current_user)


@router.get("/user", response_model=IncidentListResponse)
def get_my_incidents(
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    db: Session = Depends(get_db),
    current_user: User = Depends(require_user)
):
    """
    Get all incidents reported by the current user.
    
    Supports pagination:
    - **page**: Page number (default: 1)
    - **page_size**: Items per page (default: 20, max: 100)
    """
    return get_user_incidents(db, current_user, page, page_size)


@router.get("/{incident_id}", response_model=IncidentResponse)
def get_incident(
    incident_id: UUID,
    db: Session = Depends(get_db),
    current_user: User = Depends(require_user)
):
    """
    Get a specific incident by ID.
    
    Only returns incidents created by the current user.
    """
    return get_incident_by_id(db, incident_id, current_user)
