package com.trendycart.eureka_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(EurekaServerApplication.class, args);
	}

}

/**@EnableEurekaServer converts our Spring Boot app into a fully functional Netflix Eureka Server.
 * This app maintains a Netflix Eureka Registry which is essentially an in-memory data structure (similar to a map) that
 * maintains information about registered Eureka clients, which are essentially our microservice instances.
 * This information includes details such as the service name, hostname, IP address, port number,
 * and instance status.
 *
 * The Eureka Server acts as a central Service that exposes the necessary HTTP endpoints through which
 * Eureka clients can interact with it. Microservices can register themselves with the Eureka Server,
 * periodically send heartbeat signals, deregister when they shut down gracefully, and query the registry
 * to discover other available service instances along with their corresponding network information,
 * such as IP addresses and port numbers.**/

