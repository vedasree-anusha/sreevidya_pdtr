from fastapi import FastAPI
from app.api.chat import router as chat_router

app = FastAPI(
    title="CampusConnect AI Service",
    version="0.1.0",
    description="AI orchestration service for CampusConnect",
)

app.include_router(chat_router, prefix="/api/v1")


@app.get("/health")
def health():
    return {"service": "campusconnect-ai", "status": "UP"}
