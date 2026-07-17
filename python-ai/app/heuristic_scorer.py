"""
Scorer heuristico de fallback.
Usado quando a API de IA nao esta configurada ou falha.
Baseado em criterios legais de prioridade (Estatuto do Idoso, CPC art. 1048, etc).
"""

PALAVRAS_ALTA_PRIORIDADE = [
    "idoso", "idosa", "68 anos", "70 anos", "80 anos", "terceira idade",
    "doenca grave", "cancer", "saude", "urgente", "urgencia",
    "deficiencia", "preso", "prisao preventiva", "risco de vida",
]

PALAVRAS_MEDIA_PRIORIDADE = [
    "familia", "alimentos", "pensao", "menor", "crianca",
]


def calcular_score_heuristico(texto: str) -> tuple[float, str]:
    texto_lower = texto.lower()

    matches_alta = [p for p in PALAVRAS_ALTA_PRIORIDADE if p in texto_lower]
    matches_media = [p for p in PALAVRAS_MEDIA_PRIORIDADE if p in texto_lower]

    if matches_alta:
        score = min(70 + len(matches_alta) * 10, 100)
        justificativa = (
            f"Score heuristico (fallback, sem IA): identificados termos de alta "
            f"prioridade legal: {', '.join(matches_alta)}."
        )
    elif matches_media:
        score = 40 + len(matches_media) * 5
        justificativa = (
            f"Score heuristico (fallback, sem IA): identificados termos de "
            f"media prioridade: {', '.join(matches_media)}."
        )
    else:
        score = 20.0
        justificativa = (
            "Score heuristico (fallback, sem IA): nenhum termo de prioridade "
            "legal identificado no texto da peticao."
        )

    return float(score), justificativa
