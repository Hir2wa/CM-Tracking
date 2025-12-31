package car.management.tracking.servlet;

import car.management.tracking.service.CarService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

public class FuelStatsServlet extends HttpServlet {

   
    private final CarService carService;

   
    public FuelStatsServlet(CarService carService) {
        this.carService = carService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
      
        String carIdStr = req.getParameter("carId");
        resp.setContentType("application/json");

        if (carIdStr == null || carIdStr.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Missing carId parameter\"}");
            return;
        }

        try {
            int carId = Integer.parseInt(carIdStr);
            
        
            Map<String, Object> stats = carService.getFuelStats(carId);

            if (stats == null) {
               // 404 status 
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\": \"Car not found\"}");
                return;
            }

         
            resp.setStatus(HttpServletResponse.SC_OK);
            PrintWriter out = resp.getWriter();
            out.println("{");
            out.println("  \"totalFuel\": " + stats.get("totalFuel") + ",");
            out.println("  \"totalCost\": " + stats.get("totalCost") + ",");
            out.println("  \"avgPer100km\": " + stats.get("avgPer100km"));
            out.println("}");
            out.flush();

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid carId format\"}");
        }
    }
}
