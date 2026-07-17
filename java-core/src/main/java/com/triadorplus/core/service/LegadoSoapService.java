package com.triadorplus.core.service;

import com.triadorplus.core.dto.DadosLegado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class LegadoSoapService {

    private static final Logger log = LoggerFactory.getLogger(LegadoSoapService.class);

    private final String soapUrl;
    private final HttpClient httpClient;

    public LegadoSoapService(@Value("${php.soap.url}") String phpSoapUrl) {
        this.soapUrl = phpSoapUrl + "/soap_server.php";
        this.httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    }

    public DadosLegado consultarProcesso(String numeroProcesso) {
        try {
            String envelope = montarEnvelope(numeroProcesso);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(soapUrl))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "\"http://triadorplus.local/legado#consultarProcesso\"")
                .POST(HttpRequest.BodyPublishers.ofString(envelope, StandardCharsets.UTF_8))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("SOAP retornou status " + response.statusCode());
            }

            Map<String, String> dados = parsearResposta(response.body());

            return new DadosLegado(
                dados.getOrDefault("unidadeOrigem", "N/A"),
                dados.getOrDefault("dataProtocoloFisico", "N/A"),
                dados.getOrDefault("situacaoLegado", "INDISPONIVEL")
            );
        } catch (Exception e) {
            log.warn("Falha ao consultar sistema legado (SOAP): {}. Prosseguindo sem enriquecimento.", e.getMessage());
            return new DadosLegado("N/A", "N/A", "SERVICO_LEGADO_INDISPONIVEL");
        }
    }

    private String montarEnvelope(String numeroProcesso) {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns1="http://triadorplus.local/legado">
              <soap:Body>
                <ns1:consultarProcesso>
                  <numeroProcesso>%s</numeroProcesso>
                </ns1:consultarProcesso>
              </soap:Body>
            </soap:Envelope>
            """.formatted(numeroProcesso);
    }

    private Map<String, String> parsearResposta(String xml) throws Exception {
        Map<String, String> resultado = new HashMap<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

        NodeList items = doc.getElementsByTagName("item");
        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            String chave = item.getElementsByTagName("key").item(0).getTextContent();
            String valor = item.getElementsByTagName("value").item(0).getTextContent();
            resultado.put(chave, valor);
        }

        return resultado;
    }
}
