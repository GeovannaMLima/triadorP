<?php

class LegadoService
{
    private array $dadosSimulados = [
        '0001234-56.2026.8.10.0001' => [
            'unidadeOrigem' => 'Cartorio Distribuidor Central - Comarca de Sao Luis',
            'dataProtocoloFisico' => '2026-01-15',
            'situacaoLegado' => 'DIGITALIZADO',
        ],
    ];

    public function consultarProcesso($numeroProcesso)
    {
        if (isset($this->dadosSimulados[$numeroProcesso])) {
            $dados = $this->dadosSimulados[$numeroProcesso];
        } else {
            $dados = [
                'unidadeOrigem' => 'Cartorio Distribuidor Central - Comarca de Sao Luis',
                'dataProtocoloFisico' => date('Y-m-d', strtotime('-15 days')),
                'situacaoLegado' => 'REGISTRO_NAO_LOCALIZADO_USANDO_PADRAO',
            ];
        }

        return [
            'numeroProcesso' => $numeroProcesso,
            'unidadeOrigem' => $dados['unidadeOrigem'],
            'dataProtocoloFisico' => $dados['dataProtocoloFisico'],
            'situacaoLegado' => $dados['situacaoLegado'],
        ];
    }
}
