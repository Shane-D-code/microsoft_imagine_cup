from pydantic import BaseModel, Field
from typing import Optional
from uuid import UUID
from datetime import datetime


# Request Schemas
class AlertCreate(BaseModel):
    """Schema for creating a new alert (admin only)."""
    title: str = Field(..., min_length=1, max_length=255)
    message: str = Field(..., min_length=1)
    severity: str = Field(..., pattern="^(LOW|MEDIUM|HIGH|CRITICAL)$")


class IncidentUpdate(BaseModel):
    """Schema for updating incident status (admin only)."""
    status: Optional[str] = Field(None, pattern="^(PENDING|UNDER_REVIEW|VERIFIED|HELP_ASSIGNED|RESOLVED)$")
    risk_score: Optional[float] = Field(None, ge=0, le=100)
    risk_level: Optional[str] = None


# Response Schemas
class DashboardStats(BaseModel):
    """Schema for dashboard statistics."""
    total_incidents: int
    pending_incidents: int
    verified_incidents: int
    resolved_incidents: int
    total_sos: int
    total_users: int
    total_admins: int
    total_alerts: int


class UserResponse(BaseModel):
    """Schema for user data response."""
    id: UUID
    name: str
    email: str
    role: str
    ability: str
    created_at: datetime
    
    class Config:
        from_attributes = True


class UserListResponse(BaseModel):
    """Schema for paginated user list."""
    users: list[UserResponse]
    total: int
    page: int
    page_size: int
