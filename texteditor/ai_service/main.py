import chromadb
from fastapi import FastAPI
from pydantic import BaseModel
import uuid
from dotenv import load_dotenv    
from google import genai
from google.genai import types
import os
import pathlib
import requests

load_dotenv()

resources_path = str(pathlib.Path(__file__).parent.parent) + "\\src\\main\\resources"

# ChromaDB setup
chroma_client = chromadb.PersistentClient(path=resources_path + "\\chroma_db_data")
collection = chroma_client.get_or_create_collection(name="user_knowledge_base")

# LLM API setup
client = genai.Client(api_key=os.getenv("GEMINI_API_KEY"))

# Local Ollama URL
ollama_url = "http://localhost:11434/api/generate"

app = FastAPI()

class AIRequest(BaseModel):
    prompt: str

class AIResponse(BaseModel):
    reply: str
    status: str

class DocumentUpload(BaseModel):
    filename: str
    content: str

class RAGRequest(BaseModel):
    question: str

class DeleteRequest(BaseModel):
    filename: str

class RAGRequest(BaseModel):
    prompt: str

@app.post("/local_ai/ask")
async def ask_local_model(request: RAGRequest):
    try:
        payload = {"model": "gemma4",
                   "prompt": request.prompt,
                   "stream": False
                   }

        response = requests.post(ollama_url, json = payload)

        if response.status_code == 200:
            response_data = response.json()
            return {"reply": response_data["response"], "status": "success"}
        else:
            return {"reply": f"Server error: {response.status_code}", "status": "error"}
    except Exception as e:
        return {"reply": f"Connection error: {str(e)}", "status": "error"}

@app.post("/gemini/delete_document")
async def delete_document(request: DeleteRequest):
    try:
        collection.delete(
            where={"source": request.filename}
        )
        
        return AIResponse(
            reply=f"All information related to '{request.filename}' has been permanently removed.", 
            status="success"
        )
        
    except Exception as e:
        print(f"Error while cleaning data: {e}") 
        return AIResponse(reply=f"Error: {str(e)}", status="error")

@app.post("/gemini/ask_docs", response_model=AIResponse)
async def ask_docs(request: RAGRequest):
    try:
        results = collection.query(
            query_texts=[request.question],
            n_results=3
        )
        retrieved_chunks = results["documents"][0]
        
        if not retrieved_chunks:
            return AIResponse(reply = "No documents found")
        
        context = "\n\n---\n\n".join(retrieved_chunks)
        rag_prompt = f"""
        You are a helpful and precise assistant. Answer the user's question based EXCLUSIVELY on the Context provided below.
        If the answer cannot be found in the Context, do not invent or extrapolate anything. Instead, reply exactly with: "Insufficient informations to provide an answer."

        Context:
        {context}

        User's Question:
        {request.question}
        """
        
        response = client.models.generate_content(
            model='gemini-2.5-flash-lite', 
            contents=rag_prompt
        )
        
        return AIResponse(reply=response.text, status="success")
    except Exception as e:
            print(f"Errore RAG: {e}") 
            return AIResponse(reply = f"An error occurred while querying the documents: {str(e)}", status="error")

@app.post("/gemini/load_embeddings")
async def load_embeddings(doc : DocumentUpload):
    try:
        chunks = doc.content.split(" ", 10)  # Split the doc content in chunks, each of one created after 10 spaces
        
        valid_chunks = [c.strip() for c in chunks if len(c.strip()) > 10]
        
        if not valid_chunks:
            return {"status": "error", "message": "Empty file or invalid text."}

        ids = [str(uuid.uuid4()) for _ in range(len(valid_chunks))]  # Unique ID for each chunk
        
        metadatas = [{"source": doc.filename} for _ in range(len(valid_chunks))]  # Store file source for each block

        collection.add(
            documents = valid_chunks,
            metadatas = metadatas,
            ids = ids
        )
        
        return {"status": "success", "message": f"Loaded {len(valid_chunks)} chunks from {doc.filename}"}
    except Exception as e:
        print(f"Error while loading the embeddings: {e}")
        return {"status": "error", "message": str(e)}

@app.post("/gemini/ask", response_model=AIResponse)
async def ask_gemini(request: AIRequest):
    try:
        response = client.models.generate_content(
            model='gemini-2.5-flash-lite', 
            contents=request.prompt,
            config=types.GenerateContentConfig(
                response_mime_type="application/json",
            )
        )
        return AIResponse(reply=response.text, status="success")
    
    except Exception as e:
        return AIResponse(reply=f"Error: {str(e)}", status="error")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host = "127.0.0.1", port = 8000)