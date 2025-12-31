package service;

import dto.CarDTO;
import dto.FuelDTO;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * HTTP Client for communicating with the Car Management backend.
 * Uses java.net.http.HttpClient (Java 11+).
 */
public class CarApiClient {

    private final String baseUrl;
    private final HttpClient httpClient;

    public CarApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newHttpClient();
    }

    // 1. Create car - POST /api/cars
    public ApiResponse createCar(CarDTO car) throws IOException, InterruptedException {
        String url = baseUrl + "/api/cars";
        String jsonBody = String.format(
            "{\"brand\":\"%s\",\"model\":\"%s\",\"year\":%d}",
            car.getBrand(), car.getModel(), car.getYear()
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }

    // 2. Add fuel - POST /api/cars/{id}/fuel
    public ApiResponse addFuel(FuelDTO fuel) throws IOException, InterruptedException {
        String url = baseUrl + "/api/cars/" + fuel.getCarId() + "/fuel";
        String jsonBody = String.format(
            "{\"liters\":%.2f,\"price\":%.2f,\"odometer\":%.2f}",
            fuel.getLiters(), fuel.getPrice(), fuel.getOdometer()
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }

    // 3. Get fuel stats - GET /api/cars/{id}/fuel/stats
    public ApiResponse getFuelStats(int carId) throws IOException, InterruptedException {
        String url = baseUrl + "/api/cars/" + carId + "/fuel/stats";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }

    // 4. Get fuel history - GET /api/cars/{id}/fuel
    public ApiResponse getFuelHistory(int carId) throws IOException, InterruptedException {
        String url = baseUrl + "/api/cars/" + carId + "/fuel";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }

    // 5. List all cars - GET /api/cars
    public ApiResponse listAllCars() throws IOException, InterruptedException {
        String url = baseUrl + "/api/cars";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }

    // 6. Get fuel stats via servlet - GET /servlet/fuel-stats?carId={id}
    public ApiResponse getFuelStatsFromServlet(int carId) throws IOException, InterruptedException {
        String url = baseUrl + "/servlet/fuel-stats?carId=" + carId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }
}
