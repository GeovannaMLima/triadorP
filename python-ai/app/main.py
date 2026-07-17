import logging
from fastapi import FastAPI
from pydantic import BaseModel

from app.ai_client import calcular_score_ia
from app.heuristic_scorer import calcular_score_heuristico

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("triador-ai")

app = FastAPI(title="Triador+ AI Service")


class ScoreRequest(BaseModel):
    texto_peticao: str


class ScoreResponse(BaseModel):
    score: float
    justificativa: str
    modelo_usado: str


@app.get("/health")
def health():
    return {"status": "ok", "service": "python-ai"}


@app.post("/score", response_model=ScoreResponse)
async def score(request: ScoreRequest):
    try:
        score_valor, justificativa, modelo = await calcular_score_ia(request.texto_peticao)
        logger.info(f"Score via IA ({modelo}): {score_valor}")
        return ScoreResponse(score=score_valor, justificativa=justificativa, modelo_usado=modelo)
    except Exception as e:
        logger.warning(f"Fallback heuristico ativado. Motivo: {e}")
        score_valor, justificativa = calcular_score_heuristico(request.texto_peticao)
        return ScoreResponse(score=score_valor, justificativa=justificativa, modelo_usado="heuristico-fallback")
