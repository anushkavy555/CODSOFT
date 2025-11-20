import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Task_4 {

    // WARNING: Replace this placeholder with a valid API key from a service like ExchangeRate-API.com
    private static final String API_KEY = "YOUR_API_KEY_HERE"; 
    private static final String API_BASE_URL = "https://v6.exchangerate-api.com/v6/";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- Real-Time Currency Conversion Utility ---");
        
        // 1. Currency Selection
        String baseCurrency = getValidCurrencyCode(scanner, "Enter the Base Currency Code (e.g., USD): ");
        String targetCurrency = getValidCurrencyCode(scanner, "Enter the Target Currency Code (e.g., EUR): ");

        // 2. Amount Input
        double amount = getValidAmount(scanner, "Enter the amount to convert: ");

        // 3. Conversion Logic
        try {
            double exchangeRate = fetchExchangeRate(baseCurrency, targetCurrency);
            
            if (exchangeRate > 0) {
                double convertedAmount = amount * exchangeRate;

                // 4. Display Result
                System.out.println("\n--- Conversion Summary ---");
                System.out.printf("Rate: 1 %s = %.4f %s\n", baseCurrency, exchangeRate, targetCurrency);
                System.out.printf("Result: %.2f %s converts to **%.2f %s**\n", 
                                  amount, baseCurrency, convertedAmount, targetCurrency);
                System.out.println("--------------------------\n");
            }

        } catch (Exception e) {
            System.err.println("\nError: Conversion failed. Could not fetch exchange rate data.");
            System.err.println("Details: " + e.getMessage());
            System.err.println("Please ensure your API key is valid and you have an active internet connection.");
        }
        
        scanner.close();
    }
    
    /**
     * Utility method to fetch the exchange rate using an HTTP GET request.
     */
    private static double fetchExchangeRate(String base, String target) throws Exception {
        String fullUrl = API_BASE_URL + API_KEY + "/latest/" + base;
        
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new Exception("API request failed with status code: " + response.statusCode());
        }

        String jsonBody = response.body();

        // **Simple JSON parsing (In a production system, use a library like Gson or Jackson)**
        String rateKey = "\"" + target + "\":";
        int keyIndex = jsonBody.indexOf(rateKey);

        if (keyIndex == -1) {
            throw new Exception("Target currency rate '" + target + "' not found in API response.");
        }

        int startIndex = keyIndex + rateKey.length();
        int endIndex = jsonBody.indexOf(",", startIndex);
        if (endIndex == -1) {
            endIndex = jsonBody.indexOf("}", startIndex);
        }
        
        String rateString = jsonBody.substring(startIndex, endIndex).trim();
        
        return Double.parseDouble(rateString);
    }
    
    /**
     * Input validation for currency codes.
     */
    private static String getValidCurrencyCode(Scanner scanner, String prompt) {
        String code = "";
        while (code.length() != 3 || !code.matches("[A-Z]+")) {
            System.out.print(prompt);
            code = scanner.next().trim().toUpperCase();
            if (code.length() != 3 || !code.matches("[A-Z]+")) {
                System.out.println("Error: Please enter a valid 3-letter currency code (e.g., USD).");
            }
        }
        return code;
    }

    /**
     * Input validation for a positive amount.
     */
    private static double getValidAmount(Scanner scanner, String prompt) {
        double amount = 0;
        while (amount <= 0) {
            System.out.print(prompt);
            try {
                if (scanner.hasNextDouble()) {
                    amount = scanner.nextDouble();
                    if (amount <= 0) {
                        System.out.println("Error: Amount must be greater than zero.");
                    }
                } else {
                    System.out.println("Error: Invalid input. Please enter a numerical amount.");
                    scanner.next(); 
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Invalid input format.");
                scanner.next();
            }
        }
        return amount;
    }
}