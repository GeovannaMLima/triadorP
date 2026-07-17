"""
Cliente da API de IA (Anthropic Claude).
Se AI_API_KEY nao estiver configurada, ou a chamada falhar,
o chamador deve usar o scorer heuristico como fallback.
"""
import os
import json
import httpx

AI_API_KEY = os.getenv("AI_API_KEY", "").strip()
ANTHROPIC_URL = "https://api.anthropic.com/v1/messages"
MODELO = "claude-3-5-haiku-20241022"

SYSTEM_PROMPT = """Voce e um assistente de triagem judicial. Analise o texto de uma peticao \
e retorne APENAS um JSON, sem nenhum texto adicional, no formato exato:
{"score": <numero de 0 a 100>, "justificativa": "<explicacao curta em portugues, max 200 caracteres>"}

Criterios de prioridade: idoso (>60 anos), doenca grave, deficiencia, reu preso, \
risco de vida, urgencia medica. Quanto mais criterios presentes, maior o score."""


async def calcular_score_ia(texto_peticao: str) -> tuple[float, str, str]:
    """
    Retorna (score, justificativa, modelo_usado).
    Lanca excecao se a chamada falhar - o chamador decide o fallback.
    """
    if not AI_API_KEY:
        raise RuntimeError("AI_API_KEY nao configurada")

    headers = {
        "x-api-key": AI_API_KEY,
        "anthropic-version": "2023-06-01",
        "content-type": "application/json",
    }
    payload = {
        "model": MODELO,
        "max_tokens": 300,
        "system": SYSTEM_PROMPT,
        "messages": [{"role": "user", "content": texto_peticao}],
    }

    async with httpx.AsyncClient(timeout=15.0) as client:
        response = await client.post(ANTHROPIC_URL, headers=headers, json=payload)
        response.raise_for_status()
        data = response.json()

    texto_resposta = data["content"][0]["text"].strip()
    resultado = json.loads(texto_resposta)

    return float(resultado["score"]), resultado["justificativa"], MODELO
