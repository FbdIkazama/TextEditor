# Text Editor Serving Local RAG Workspace

A desktop text editor built with a **Client-Server architecture** combining a **Java Swing (MVC)** frontend with a **Python FastAPI** backend. Designed to evolve beyond a standard text editor into a **privacy-first AI Workspace** supporting local Retrieval-Augmented Generation (**ChromaDB**) with cloud inference (**Google Gemini API**), alongside a temporarily disabled scaffold for future local **Ollama** integration.

## Key Features

- **Text Editing and general features:** File management (New, Open, Save, Save As), Undo/Redo, Cut/Copy/Paste, and Find & Replace (Prev/Next, Replace, Replace All).
- **Local RAG Pipeline (ChromaDB):**
  - Manual document ingestion (`.txt` and general plain-text files such as source code) with explicit user control over indexed data. Future improvements will add `.pdf` file ingestion powered by **Apache PDFBox**.
  - Text chunking and persistent local vector storage tagged with file metadata (`source`) for targeted document deletion.
- **Collapsible AI Assistant Sidebar:** VS Code-style toggleable right panel for querying indexed documents in natural language with grounded prompts.
- **Hybrid Inference Support:**
  - **Cloud Fallback:** Integration with the **Google Gemini API** via the `google-genai` SDK.
  - **Local / Privacy-First (WIP):** Temporarily disabled basic structure prepared to enable connections to a local **Ollama** server (`http://localhost:11434`) to keep sensitive documents on-device.
- **AI Writing Utilities:** Summarize, Grammar Fix (structured JSON output parsing), and context-aware Autocomplete.
- **Asynchronous Service Orchestration:** Background startup of the FastAPI server using Java `CompletableFuture` and socket polling, keeping the Swing Event Dispatch Thread (EDT) responsive while gracefully toggling AI controls based on engine readiness.

## Prerequisites

- **Java JDK** (11+ recommended for `HttpClient` and `ProcessHandle`)
- **Apache Maven**
- **Python 3.10+**
- **Optional (Cloud AI):** A Google Gemini API key

## Tech Stack

- **Frontend / Desktop:** Java, Swing (MVC), `java.net.http.HttpClient`, `CompletableFuture`, `ProcessHandle`
- **Build & Testing:** Maven, JUnit, Apache PDFBox (planned for PDF ingestion), Jackson
- **Backend / AI Service:** Python, FastAPI, Uvicorn, Pydantic
- **Vector Store and Retrieval:** ChromaDB (persistent local client)
- **LLM Engines:** Google Gemini API (`google-genai`), Ollama (local SLM inference — WIP)

## Installation and Setup

### 1. Clone the repository
```bash
git clone https://github.com/FbdIkazama/TextEditor.git
cd TextEditor
```

### 2. Configure the Python AI Service
```bash
python -m venv .venv

# Windows (PowerShell)
.venv\Scripts\Activate.ps1

# Linux / macOS
source .venv/bin/activate

pip install fastapi uvicorn pydantic chromadb requests google-genai python-dotenv
```

### 3. Configure Gemini API Key (Optional — Cloud AI)
If you plan to use Gemini cloud features, create a `.env` file in `texteditor/ai_service/`:

```env
GEMINI_API_KEY=your_api_key_here
```

## Running the App

Run the Java entry point (`texteditor.Main`) from your IDE or via Maven:

```bash
cd texteditor
mvn exec:java -Dexec.mainClass="texteditor.Main"
```

## Roadmap

- Shift the project to a privacy-first architecture through local SLMs inference (**ChromaDB + Ollama**).
- Enable `.pdf` document ingestion via **Apache PDFBox**.
- Add automated chunking strategies (sliding window / overlap) to improve retrieval recall on dense PDFs.
- Enable file management on the RAG database (removing or editing through temporary cloned files).

## Architecture

```text
[ Java Swing Client (MVC) ]
  ├── UI & Toolbar / RAG Sidebar (SwingTextEditorView)
  ├── Client-side PDF Extraction (Apache PDFBox — planned)
  ├── Async HTTP Client (java.net.http.HttpClient + Jackson)
  └── Process Lifecycle Manager (Python & Ollama via ProcessHandle)
            │
            ▼ HTTP / JSON (127.0.0.1:8000)
[ Python FastAPI Backend (ai_service/main.py) ]
  ├── /gemini/ask               -> Cloud LLM assistance
  ├── /gemini/load_embeddings   -> Chunking and ChromaDB ingestion
  ├── /gemini/ask_docs          -> Semantic retrieval + RAG prompt
  ├── /gemini/delete_document   -> Metadata-filtered deletion
  └── /local_ai/ask             -> Local inference via Ollama (127.0.0.1:11434 — WIP / disabled)
```