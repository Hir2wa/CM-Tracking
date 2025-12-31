package car.management.tracking.config;

import car.management.tracking.service.CarService;
import car.management.tracking.servlet.FuelStatsServlet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServletConfig {

    @Autowired
    private CarService carService;

    @Bean
    public ServletRegistrationBean<FuelStatsServlet> fuelStatsServletRegistration() {
        FuelStatsServlet servlet = new FuelStatsServlet(carService);
        
        ServletRegistrationBean<FuelStatsServlet> registration = 
            new ServletRegistrationBean<>(servlet, "/servlet/fuel-stats");
        registration.setName("FuelStatsServlet");
        registration.setLoadOnStartup(1);
        return registration;
    }
}
