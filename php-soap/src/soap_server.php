<?php

require_once __DIR__ . '/legado_service.php';

ini_set('soap.wsdl_cache_enabled', '0');

$server = new SoapServer(null, [
    'uri' => 'http://triadorplus.local/legado',
]);

$server->setClass('LegadoService');
$server->handle();
