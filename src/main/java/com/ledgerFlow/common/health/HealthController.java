package com.ledgerFlow.common.health;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private  final String appName;


    public HealthController(  @Value( "${spring.application.name}")String appName) {
        this.appName = appName;
    }


    @GetMapping("/health")
    public HealthResponse health(){
        return  new HealthResponse("UP",appName);
    }
}
