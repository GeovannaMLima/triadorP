"""
Cliente da API de IA (Groq - modelos Llama, compativel com formato OpenAI).
Se AI_API_KEY nao estiver configurada, ou a chamada falhar,
o chamador deve usar o scorer heuristico como fallback.
"""
import os
import json
import httpx

AI_API_KEY = os.getenv("AI_API_KEY", "").strip()
GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"
MODELO = "llama-3.3-70b-versatile"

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
        "Authorization": f"Bearer {AI_API_KEY}",
        "Content-Type": "application/json",
    }
    payload = {
        "model": MODELO,
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": texto_peticao},
        ],
        "response_format": {"type": "json_object"},
        "temperature": 0.2,
    }

    async with httpx.AsyncClient(timeout=15.0) as client:
        response = await client.post(GROQ_URL, headers=headers, json=payload)
        response.raise_for_status()
        data = response.json()

    texto_resposta = data["choices"][0]["message"]["content"].strip()
    resultado = json.loads(texto_resposta)

    return float(resultado["score"]), resultado["justificativa"], MODELO
