from fastapi import FastAPI

app = FastAPI(title="Triador+ AI Service")

@app.get("/health")
def health():
    return {"status": "ok", "service": "python-ai"}
