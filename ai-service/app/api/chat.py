from fastapi import APIRouter
from pydantic import BaseModel, Field
from app.workflows.graph import run_assistant

router = APIRouter()


class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=4000)
    conversation_id: str | None = None
    # In production, identity must come from validated service authentication,
    # not from an arbitrary role/user_id supplied by the browser.
    access_token: str | None = None


class ChatResponse(BaseModel):
    answer: str
    conversation_id: str | None = None


@router.post("/chat", response_model=ChatResponse)
def chat(request: ChatRequest):
    result = run_assistant(request.message)
    return ChatResponse(
        answer=result["answer"],
        conversation_id=request.conversation_id,
    )
