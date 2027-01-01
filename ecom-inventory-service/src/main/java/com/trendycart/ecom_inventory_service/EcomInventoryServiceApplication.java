package com.trendycart.ecom_inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EcomInventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcomInventoryServiceApplication.class, args);
	}
	/* To run another instance of any service -
	1. Go to that service's folder via terminal.
	2. Run this command - mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"
	(the JVM arguments given override the ones passed in application.yaml)
	 */

	/*Resilience - In terms of distributed microservices, it's the ability of a system to recover from
	failure without taking down the entire system. For example, if inventory service is down due to some
	reason, then order service should handle its failure gracefully rather than getting collapsed
	(possibly order service can fall back to a default implementation).
	On the other hand, fault tolerance is the ability of the system to continue functioning normally even
	if one of the components has failed. For example, suppose there are 3 instances of inventory service
	and one of them goes down. So order service should switch to calling only the remaining two.

	 Cascading Failure - For the flow - Client → API Gateway → Order Service → Inventory Service
	 Suppose Order Service has 200 request threads, receives 50 requests per second,
	 and has no timeout on its inventory calls.

	1.Inventory's database slows down, so each inventory call now takes 30 seconds.
	2. Every Order Service thread that calls Inventory sits waiting.
	3. At 50 requests per second, all 200 threads are busy within 4 seconds.
	4. Order Service can't serve anything now, including endpoints that never touch Inventory.
	The gateway's requests to Order Service pile up and time out.
	Errors we may see- 504 Gateway timeout, 429 - Rate limit exceeded/
	A cascading failure is when one slow or failed service drags down the services that depend on it.
	* */

	/*Retry pattern-Suppose order service is trying to call inventory service but due to some temporary issue
	* like - connection refused, rate limit reached, the call failed. In such cases, its beneficial to use
	* retry pattern inside order service so that an attempt to call inventory service can be made again.
	* Sometimes, it's not suggested to call the service immediately after the initial call has failed.
	* So the calling service can wait for few seconds before retrying. This is called backoff time.
	* There are 2 ways to implement retry pattern -
	* 1. Using Spring retry
	* 2. Using Resilience4j library.
	* */

	/* How to implement retry pattern using Spring retry -
	1. Add the necessary dependencies -
		<dependency>
			<groupId>org.springframework.retry</groupId>
			<artifactId>spring-retry</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-aspectj</artifactId>
		</dependency>
	2. Add @EnableRetry to main class of order service
	3. Use Retryable annotation on the method inside which we are calling the inventory service

	How Spring Retry works internally?
	1. First of all, we created an InventoryService class and inside that we injected InventoryClient. Then we
	created a method -
	    public InventoryDto getInventory(Long productId){
        System.out.println("Calling inventory service for productId: " + productId);
        return inventoryClient.getInventory(productId);
    }
    and now inside OrderService's placeOrder method we called this -
    InventoryDto inventoryDto = inventoryService.getInventory(productId);
   2. We will see shortly why we moved our logic of fetching inventory to InventoryService. Next, we annotated
   main class of ecom-order-service with @EnableRetry. @EnableRetry tells Spring to scan methods annotated
   with @Retryable. If a method is annotated with @Retryable, then at runtime, Spring Boot will provide a
   proxy bean for the class containing the @Retryable method. This proxy bean sits between the calling bean
   (here OrderService) and the actual bean (InventoryService). The purpose of this bean is to perform
   additional operations around this method like -
   a. Check whether the method throws an exception  (in case of @Retryable)
   b. Retry the method if it fails (in case of @Retryable)
   c. Check whether the user has permission to execute it (in case @PreAuthorize)

   3. Now one may think that the above logics can be written in getInventory method of InventoryService
   itself. But it's not advised to mix business logic with cross-cutting concerns (cross-cutting concerns
   are basically non-functional requirements or in other words issues that affect multiple functionalities
   e.g. - implementing retrying/rate limiting for orders, payments, etc).
   4. Now when OrderService's placeOrder calls InventoryService's getInventory. This call is intercepted by
   the InventoryService Proxy.
   5. This proxy internally calls RetryOperationsInterceptor's invoke method.
	* */
}
