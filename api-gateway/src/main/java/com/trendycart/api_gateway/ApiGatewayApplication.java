package com.trendycart.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {
	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}


    /* The need of API Gateway -
    1. Suppose our mobile/website (acting as the client) needs to call the
    backend services like - order service, inventory service or payment service. Now these backend services
    keep pulling updates from Eureka server about one another. However, our client also needs to know about
    the URLs of these microservices. Also, it needs to map/know which endpoint (like /placeOrder) belongs to
    which service.
    2. Even if we write the above urls and mapping logic in our client app, we also need to make changes to this
    app whenever our service url or port changes.
    3.Now one may ask that why our client cannot just talk to Eureka server and fetch details of the microservices?
    Ideally, it shouldn't because of 2 reasons - one is that Eureka server houses a registry of all the backend micro-
    services. Also, our client shouldn't take the pain of checking with Eureka server again and again for the location
    of services.
    3. Now suppose we are using JWT authentication logic for authenticating our users. Now it doesn't make sense to implement
    this authentication logic for each & every microservice. Same goes for rate limiting.
    4. So we can implement JWT authentication and rate limiting logic at one place - i.e. in our API Gateway. Also,
    we can house our the routing logic (which service to call for which endpoint) inside our API Gateway.
    5. Also, it's not wise to expose internal services to the internet.
    6. We know that for each service we use some kind of logging library like SLF4J. However, to know what happened
    to that request before it hit the microservices, we can implement logging in our API Gateway. For e.g. -
    (i) If the JWT is invalid, you get a 401
    (ii) If a client hits the rate limit, you get a 429
    7. Also, the gateway generates a unique ID per request and passes it on as a header. Every service includes this
    ID in its log lines, so you can follow one user request through the gateway, Order, Payment and Inventory (Recall
    OOE MDSP Integration where we were using UUID as correlationId and sending it in the header of HTTP Call to MDSP).

    Benefits of API Gateway -
    1. Acts as the single entry point for all the microservices.
    2. Centralized authentication.
    3. Logging requests/responses to know what happens to them before they hit the microservices
    4. Rate limiting
    5. Service Discovery Integration
    6. Request and Response transformation (e.g adding correlationId to the header of incoming request)
    *
    We can do routing in API Gateway via 2 means -
    A. Static Routing - We can configure microservices' URL, Port, etc. in API gateway itself
    B. For dynamic routing - We can configure the spring app name like this in yaml config -
    uri: lb://ecom-order-service
    */

	/*
	* How to integrate API gateway with order & inventory service and eureka server how to test it -
	* 1.Create a S.Boot app using start.spring.io and add the following dependency to it -
	* 		<dependency>
			<groupId>org.springframework.cloud</groupId>
			<artifactId>spring-cloud-starter-gateway-server-webflux</artifactId>
		</dependency>
	  2. Make API Gateway a Eureka client so that it can keep fetching the service registry (i.e. details of all
	  * eureka clients) automatically.
	  3. Do the static/dynamic routing in API Gateway.
	  4. If we want to use the default RoundRobinLoadBalancer of API Gateway, we need to use lb:// prefix
	  * when configuring the uri of the services to be called.
	  5. Testing - call inventory service like this - http://localhost:9090/inventory/add (9090 is
	  * API Gateway's port). Now our gateway will check the eureka cache for the ecom-inventory-service
	  * and distributes traffic across active instances in round-robin fashion.
	* */

}
