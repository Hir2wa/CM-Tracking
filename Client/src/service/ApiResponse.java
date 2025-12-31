package service;

/**
 * API Response wrapper containing HTTP status code and response body.
 * Makes it easy to check if a request succeeded or failed.
 */
public class ApiResponse {
    private final int statusCode;
    private final String body;

    public ApiResponse(int statusCode, String body) {
        this.statusCode = statusCode;
        this.body = body;
    }

    // Get the HTTP status code (200, 404, etc.)
    public int getStatusCode() { 
        return statusCode; 
    }
    
    // Get the response body (JSON string)
    public String getBody() { 
        return body; 
    }
    
    // Check if request was successful (status 200-299)
    public boolean isSuccess() { 
        return statusCode >= 200 && statusCode < 300; 
    }
    
    // Check if resource was not found (status 404)
    public boolean isNotFound() { 
        return statusCode == 404; 
    }
}
