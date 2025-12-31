import dto.CarDTO;
import dto.FuelDTO;
import service.CarApiClient;
import service.ApiResponse;

import java.util.Scanner;


public class App {

    private static Scanner scanner = new Scanner(System.in);
    private static CarApiClient apiClient = new CarApiClient("http://localhost:9090");

    public static void main(String[] args) throws Exception {
        // If CLI arguments provided, handle them (REQUIRED by assignment)
        if (args.length > 0) {
            handleCliCommand(args);
            return;
        }
        
        // Otherwise, run interactive menu (BONUS feature)
        while (true) {
            showMenu();
            int choice = readIntZeroOrPositive("Enter your choice: ");

            switch (choice) {
                case 1: createCar(); break;
                case 2: addFuel(); break;
                case 3: fuelStats(); break;
                case 4: fuelHistory(); break;
                case 5: listAllCars(); break;
                case 6: servletFuelStats(); break;
                case 0: exit(); break;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    // ============ CLI COMMANDS (REQUIRED) ============

    private static void handleCliCommand(String[] args) throws Exception {
        String command = args[0];
        
        switch (command) {
            case "create-car":
                cliCreateCar(args);
                break;
            case "add-fuel":
                cliAddFuel(args);
                break;
            case "fuel-stats":
                cliFuelStats(args);
                break;
            case "list-cars":
                cliListCars();
                break;
            default:
                System.out.println("Unknown command: " + command);
                printUsage();
        }
    }

    private static void cliListCars() throws Exception {
        ApiResponse response = apiClient.listAllCars();
        
        if (response.isSuccess()) {
            String body = response.getBody();
            if (body.equals("[]")) {
                System.out.println("No cars found.");
            } else {
                String[] cars = body.split("\\{");
                int count = 0;
                for (String carData : cars) {
                    if (carData.contains("\"brand\"")) {
                        String id = extractJsonValue(carData, "id");
                        String brand = extractJsonValue(carData, "brand").replace("\"", "");
                        String model = extractJsonValue(carData, "model").replace("\"", "");
                        String year = extractJsonValue(carData, "year");
                        
                        if (!brand.isEmpty() && !id.equals("0")) {
                            count++;
                            System.out.println("Car #" + count + "  |  ID: " + id + "  |  Brand: " + brand + "  |  Model: " + model + "  |  Year: " + year);
                        }
                    }
                }
                if (count == 0) System.out.println("No cars found.");
            }
        } else {
            System.out.println("Error fetching cars!");
        }
    }

  
    private static void cliCreateCar(String[] args) throws Exception {
        String brand = null, model = null;
        int year = 0;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--brand") && i + 1 < args.length) brand = args[++i];
            else if (args[i].equals("--model") && i + 1 < args.length) model = args[++i];
            else if (args[i].equals("--year") && i + 1 < args.length) year = Integer.parseInt(args[++i]);
        }

        if (brand == null || model == null || year == 0) {
            System.out.println("Usage: create-car --brand <brand> --model <model> --year <year>");
            return;
        }

        ApiResponse response = apiClient.createCar(new CarDTO(brand, model, year));
        if (response.isSuccess()) {
            System.out.println("Car created successfully!");
            System.out.println("ID: " + extractJsonValue(response.getBody(), "id"));
        } else {
            System.out.println("Error creating car!");
        }
    }

    // add-fuel --carId 1 --liters 40 --price 52.5 --odometer 45000
    private static void cliAddFuel(String[] args) throws Exception {
        int carId = 0;
        double liters = 0, price = 0, odometer = 0;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--carId") && i + 1 < args.length) carId = Integer.parseInt(args[++i]);
            else if (args[i].equals("--liters") && i + 1 < args.length) liters = Double.parseDouble(args[++i]);
            else if (args[i].equals("--price") && i + 1 < args.length) price = Double.parseDouble(args[++i]);
            else if (args[i].equals("--odometer") && i + 1 < args.length) odometer = Double.parseDouble(args[++i]);
        }

        if (carId == 0 || liters == 0 || price == 0 || odometer == 0) {
            System.out.println("Usage: add-fuel --carId <id> --liters <liters> --price <price> --odometer <odometer>");
            return;
        }

        ApiResponse response = apiClient.addFuel(new FuelDTO(carId, liters, price, odometer));
        if (response.isSuccess()) {
            System.out.println("Fuel added successfully!");
        } else if (response.isNotFound()) {
            System.out.println("Error: Car not found!");
        } else {
            System.out.println("Error adding fuel!");
        }
    }

   
    private static void cliFuelStats(String[] args) throws Exception {
        int carId = 0;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--carId") && i + 1 < args.length) carId = Integer.parseInt(args[++i]);
        }

        if (carId == 0) {
            System.out.println("Usage: fuel-stats --carId <id>");
            return;
        }

        ApiResponse response = apiClient.getFuelStats(carId);
        if (response.isSuccess()) {
            String body = response.getBody();
            System.out.println("Total fuel: " + extractJsonValue(body, "totalFuel") + " L");
            System.out.println("Total cost: " + extractJsonValue(body, "totalCost"));
            System.out.println("Average consumption: " + extractJsonValue(body, "avgPer100km") + " L/100km");
        } else if (response.isNotFound()) {
            System.out.println("Error: Car not found!");
        } else {
            System.out.println("Error fetching stats!");
        }
    }

    private static void printUsage() {
        System.out.println("\nUsage:");
        System.out.println("  create-car --brand <brand> --model <model> --year <year>");
        System.out.println("  add-fuel --carId <id> --liters <liters> --price <price> --odometer <odometer>");
        System.out.println("  fuel-stats --carId <id>");
        System.out.println("  list-cars");
        System.out.println("\nOr run without arguments for interactive menu.");
    }

    // ============ MENU ============

    private static void showMenu() {
        System.out.println("\n====================================================");
        System.out.println("       Car Management & Fuel Tracking System");
        System.out.println("====================================================");
        System.out.println("  1 -> Create Car");
        System.out.println("  2 -> Add Fuel");
        System.out.println("  3 -> View Fuel Stats (REST API)");
        System.out.println("  4 -> View Fuel History");
        System.out.println("  5 -> List All Cars");
        System.out.println("  6 -> View Fuel Stats (Servlet)");
        System.out.println("  0 -> Exit");
        System.out.println("====================================================");
    }

    // ============ MENU HANDLERS ============

    private static void createCar() {
        System.out.println("\n--- Create a Car ---");
        String brand = readNonEmptyString("Brand: ");
        String model = readNonEmptyString("Model: ");
        int year = readYear("Year: ");

        CarDTO carDTO = new CarDTO(brand, model, year);
        try {
            ApiResponse response = apiClient.createCar(carDTO);
            
            if (response.isSuccess()) {
                String body = response.getBody();
                System.out.println("Car created successfully!");
                System.out.println("  ID: " + extractJsonValue(body, "id"));
                System.out.println("  Brand: " + extractJsonValue(body, "brand").replace("\"", ""));
                System.out.println("  Model: " + extractJsonValue(body, "model").replace("\"", ""));
                System.out.println("  Year: " + extractJsonValue(body, "year"));
            } else {
                System.out.println("Error creating car!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addFuel() {
        System.out.println("\n--- Add Fuel ---");
        listAllCars();

        int carId = readPositiveInt("Enter Car ID: ");
        double liters = readPositiveDouble("Liters: ");
        double price = readPositiveDouble("Price: ");
        
        // Validate odometer is increasing
        double lastOdometer = getLastOdometerReading(carId);
        double odo;
        
        while (true) {
            odo = readPositiveDouble("Odometer (current km): ");
            if (lastOdometer > 0 && odo <= lastOdometer) {
                System.out.println("WARNING: Odometer must be > " + lastOdometer + " km!");
                System.out.print("Re-enter? (Y/N): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("N")) break;
            } else {
                break;
            }
        }

        FuelDTO fuelDTO = new FuelDTO(carId, liters, price, odo);
        try {
            ApiResponse response = apiClient.addFuel(fuelDTO);
            
            if (response.isSuccess()) {
                System.out.println("Fuel added successfully!");
                System.out.println("  Liters: " + liters);
                System.out.println("  Price: " + price);
                System.out.println("  Odometer: " + odo + " km");
            } else if (response.isNotFound()) {
                System.out.println("Car not found!");
            } else {
                System.out.println("Error adding fuel!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static double getLastOdometerReading(int carId) {
        try {
            ApiResponse response = apiClient.getFuelHistory(carId);
            if (!response.isSuccess() || response.getBody().equals("[]")) {
                return 0;
            }
            
            double maxOdo = 0;
            String[] entries = response.getBody().split("\\{");
            for (String entry : entries) {
                if (entry.contains("odometer")) {
                    try {
                        double odo = Double.parseDouble(extractJsonValue(entry, "odometer"));
                        maxOdo = Math.max(maxOdo, odo);
                    } catch (NumberFormatException e) {
                        
                    }
                }
            }
            return maxOdo;
        } catch (Exception e) {
            return 0;
        }
    }

    private static void fuelStats() {
        System.out.println("\n--- Fuel Stats (REST API) ---");
        listAllCars();

        int carId = readPositiveInt("Enter Car ID: ");
        try {
            ApiResponse response = apiClient.getFuelStats(carId);

            if (response.isNotFound()) {
                System.out.println("Car not found!");
            } else if (response.isSuccess()) {
                String body = response.getBody();
                System.out.println("\n--- Statistics ---");
                System.out.println("  Total fuel: " + extractJsonValue(body, "totalFuel") + " L");
                System.out.println("  Total cost: " + extractJsonValue(body, "totalCost"));
                System.out.println("  Average: " + extractJsonValue(body, "avgPer100km") + " L/100km");
            } else {
                System.out.println("Error fetching stats!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void servletFuelStats() {
        System.out.println("\n--- Fuel Stats (Servlet) ---");
        listAllCars();

        int carId = readPositiveInt("Enter Car ID: ");
        try {
            ApiResponse response = apiClient.getFuelStatsFromServlet(carId);

            if (response.isNotFound()) {
                System.out.println("Car not found!");
            } else if (response.isSuccess()) {
                String body = response.getBody();
                System.out.println("\n--- Statistics (Servlet) ---");
                System.out.println("  Total fuel: " + extractJsonValue(body, "totalFuel") + " L");
                System.out.println("  Total cost: " + extractJsonValue(body, "totalCost"));
                System.out.println("  Average: " + extractJsonValue(body, "avgPer100km") + " L/100km");
            } else {
                System.out.println("Error fetching stats!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void fuelHistory() {
        System.out.println("\n--- Fuel History ---");
        listAllCars();
        
        int carId = readPositiveInt("Enter Car ID: ");
        try {
            ApiResponse response = apiClient.getFuelHistory(carId);
            
            if (response.isNotFound()) {
                System.out.println("Car not found!");
            } else if (response.isSuccess()) {
                String body = response.getBody();
                if (body.equals("[]")) {
                    System.out.println("No fuel entries for this car.");
                } else {
                    System.out.println("\n--- Fuel Entries ---");
                    String[] entries = body.split("\\{");
                    int count = 0;
                    for (String entry : entries) {
                        if (entry.contains("liters")) {
                            count++;
                            System.out.println("Entry " + count + ":");
                            System.out.println("  Liters: " + extractJsonValue(entry, "liters"));
                            System.out.println("  Price: " + extractJsonValue(entry, "price"));
                            System.out.println("  Odometer: " + extractJsonValue(entry, "odometer") + " km");
                        }
                    }
                    if (count == 0) System.out.println("No fuel entries.");
                }
            } else {
                System.out.println("Error fetching history!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void listAllCars() {
        System.out.println("\n--- Available Cars ---");
        try {
            ApiResponse response = apiClient.listAllCars();
            
            if (response.isSuccess()) {
                String body = response.getBody();
                if (body.equals("[]")) {
                    System.out.println("No cars found.");
                } else {
                    String[] cars = body.split("\\{");
                    int count = 0;
                    for (String carData : cars) {
                        if (carData.contains("\"brand\"")) {
                            String id = extractJsonValue(carData, "id");
                            String brand = extractJsonValue(carData, "brand").replace("\"", "");
                            String model = extractJsonValue(carData, "model").replace("\"", "");
                            String year = extractJsonValue(carData, "year");
                            
                            if (!brand.isEmpty() && !id.equals("0")) {
                                count++;
                                System.out.println("  Car #" + count + "  |  ID: " + id + "  |  Brand: " + brand + "  |  Model: " + model + "  |  Year: " + year);
                            }
                        }
                    }
                    if (count == 0) System.out.println("No cars found.");
                }
            } else {
                System.out.println("Error fetching cars!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ============ JSON HELPER ============

    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int start = json.indexOf(searchKey);
        if (start == -1) return "0";
        start += searchKey.length();
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        
        int end = start;
        while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
        return json.substring(start, end).trim();
    }

    // ============ INPUT HELPERS ============

    private static String readNonEmptyString(String message) {
        String value;
        do {
            System.out.print(message);
            value = scanner.nextLine().trim();
            if (value.isEmpty()) System.out.println("Cannot be empty!");
        } while (value.isEmpty());
        return value;
    }

    private static int readYear(String message) {
        while (true) {
            try {
                System.out.print(message);
                int year = Integer.parseInt(scanner.nextLine().trim());
                if (year > 1885 && year <= 2025) return year;
                System.out.println("Enter year between 1886-2025!");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number!");
            }
        }
    }

    private static int readPositiveInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value > 0) return value;
                System.out.println("Must be positive!");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number!");
            }
        }
    }

    private static double readPositiveDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value > 0) return value;
                System.out.println("Must be positive!");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number!");
            }
        }
    }

    private static int readIntZeroOrPositive(String message) {
        while (true) {
            try {
                System.out.print(message);
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= 0) return value;
                System.out.println("Enter 0 or positive!");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number!");
            }
        }
    }

    private static void exit() {
        System.out.print("Exit? (Y/N): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Goodbye!");
            System.exit(0);
        }
    }
}
