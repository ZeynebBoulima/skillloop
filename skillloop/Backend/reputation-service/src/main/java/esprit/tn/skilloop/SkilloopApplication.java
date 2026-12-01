package esprit.tn.skilloop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class SkilloopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkilloopApplication.class, args);
    }

}
