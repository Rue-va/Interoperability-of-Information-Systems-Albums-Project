package hr.algebra.albums_backend.controller;

import hr.algebra.albums_backend.grpc.CityRequest;
import hr.algebra.albums_backend.grpc.TemperatureResponse;
import hr.algebra.albums_backend.grpc.WeatherServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*")
public class WeatherController {

    @GetMapping
    public List<Map<String, String>> getWeather(@RequestParam String city) {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();
        try {
            WeatherServiceGrpc.WeatherServiceBlockingStub stub =
                    WeatherServiceGrpc.newBlockingStub(channel);
            CityRequest request = CityRequest.newBuilder()
                    .setCityName(city)
                    .build();
            TemperatureResponse response = stub.getTemperature(request);
            return response.getResultsList().stream()
                    .map(r -> Map.of(
                            "city", r.getCity(),
                            "temperature", r.getTemperature(),
                            "description", r.getDescription()
                    ))
                    .collect(Collectors.toList());
        } finally {
            channel.shutdown();
        }
    }
}