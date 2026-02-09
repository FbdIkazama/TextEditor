from fastapi import FastAPI
from pydantic import BaseModel
from dotenv import load_dotenv    
from google import genai
import os

load_dotenv()

client = genai.Client(api_key=os.getenv("GEMINI_API_KEY"))

app = FastAPI()

class AIRequest(BaseModel):
    prompt: str

class AIResponse(BaseModel):
    reply: str
    status: str

@app.post("/gemini/ask", response_model=AIResponse)
async def ask_gemini(request: AIRequest):
    try:
        response = client.models.generate_content(
            model='gemini-2.5-flash-lite', 
            contents=request.prompt)
        return AIResponse(reply=response.text, status="success")
    
    except Exception as e:
        return AIResponse(reply=f"Error: {str(e)}", status="error")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host = "127.0.0.1", port = 8000)