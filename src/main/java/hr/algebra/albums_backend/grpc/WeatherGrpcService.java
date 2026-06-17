package hr.algebra.albums_backend.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.*;
import java.io.StringReader;

@GrpcService
public class WeatherGrpcService extends WeatherServiceGrpc.WeatherServiceImplBase {

    private static final String DHMZ_URL =
            "https://vrijeme.hr/hrvatska_n.xml";

    @Override
    public void getTemperature(CityRequest request,
                               StreamObserver<TemperatureResponse> responseObserver) {
        try {
            // Step 1: Fetch live XML from DHMZ
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<byte[]> response = restTemplate.getForEntity(DHMZ_URL, byte[].class);
            String xml = new String(response.getBody(), "Windows-1250");

            // Step 2: Parse the XML
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = factory.newDocumentBuilder();
            Document doc = docBuilder.parse(
                    new InputSource(new StringReader(xml)));

            // Step 3: XPath to find cities matching the search term
            XPath xpath = XPathFactory.newInstance().newXPath();
            String searchTerm = request.getCityName().toLowerCase();
            String expression = "//Grad[contains(" +
                    "translate(GradIme," +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ'," +
                    "'abcdefghijklmnopqrstuvwxyz')" +
                    ",'" + searchTerm + "')]";

            NodeList nodes = (NodeList) xpath.evaluate(
                    expression, doc, XPathConstants.NODESET);

            // Step 4: Build the response
            TemperatureResponse.Builder responseBuilder =
                    TemperatureResponse.newBuilder();

            for (int i = 0; i < nodes.getLength(); i++) {
                Element grad = (Element) nodes.item(i);

                String cityName = getTagValue(grad, "GradIme");
                String temp = getTagValue(grad, "Temp");
                String description = getTagValue(grad, "Vrijeme");

                CityTemperature cityTemp = CityTemperature.newBuilder()
                        .setCity(cityName)
                        .setTemperature(temp)
                        .setDescription(description != null ? description : "")
                        .build();

                responseBuilder.addResults(cityTemp);
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Error: " + e.getMessage())
                            .asRuntimeException()
            );
        }
    }

    private String getTagValue(Element element, String tagName) {
        NodeList list = element.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }
}