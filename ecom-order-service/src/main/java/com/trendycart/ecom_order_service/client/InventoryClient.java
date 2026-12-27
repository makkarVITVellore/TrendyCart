package com.trendycart.ecom_order_service.client;

import com.trendycart.ecom_order_service.dto.InventoryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;


/**V. Imp Note - The name attribute in @FeignClient should be the same name configured in application.yaml
 * under spring.application.name (of the service to be called) because this will be the name used by
 * eureka server to identify our service. So since inventory service's name in yaml config is ecom-inventory-service,
 * same name should be configured here as well.**/

@FeignClient(name = "ecom-inventory-service") //temporarily removed url="http://localhost:8090 to test service discovery
public interface InventoryClient {

        //We call Feign a declarative client because we declare only the interface and methods
        //and not their implementations

        @GetMapping("/inventory/stock/{productId}")
        InventoryDto getInventory(@PathVariable Long productId);

        @PutMapping("/inventory/update")
        String updateInventory(@RequestBody InventoryDto inventoryDto);

        /** Feign Client internal working (very high level - to be understood in further detail) -
         * 1. @EnableFeignClients - Tells Spring Boot to scan all interfaces with @FeignClient -@startup
         * 2. For all interfaces annotated with @FeignClient - a proxy bean is provided by Feign mechanism
         * 3. This proxy bean internally calls an InvocationHandler's method to create a bluprint/template
         * of the http request called RequestTemplate.
         * 4. SpringEncoder uses appropriate HttpMessageConverter to serialize this request.
         * 5. FeignClient uses an underlying Http client like default feign http client or
         * FeignBlockingLoadBalancerClient to send the call.
         * 6. SpringDecoder decodes the response using appropriate HttpMessageConverter.
         * 7. The response is returned.
         * **/

        /**Service Discovery Internal Working (Eureka Client side registration)-
         * 1. Spring Boot app is started. (Order/Inventory Service)
         * 2. An instance of InstanceInfo is created during startup which holds the app name, instance ID,
         *    IP, host name, port, status, health-check URL
         * 3. An instance of DiscoveryClient is created and its register method is called. In this internally
         * a POST request is made to the eureka server with the InstanceInfo as the body (JSON or XML).
         * 4.The eureka server's ApplicationResource.addInstance() receives it, validates it, and calls
         * registry.register(info, ...)
         * 5. Now after a fixed interval (by default 30 sec), our eureka clients make a GET request to the
         * eureka server to fetch updated list of instances of the available services.
         * 6. Now one might wonder whether everytime our eureka client will fetch the instance details before
         * hitting the other service? No, they don't. Each eureka client maintains a local cache and whenever
         * our client sends this GET request to server to get the updated instance details, its local cache is
         * refreshed(At startup time, 'full fetch' happens - which means client fetches the entire list of all
         * registered services and instances. In periodic GET request/refresh, 'delta fetch' happens -
         * Information of only instances modified in the last ~3 minutes).
         * 7.Now one more question may arise, that how eureka server know which instances are in working condition/
         * healthy and which are down? Each client sends a PUT call (apart from the delta fetch), to
         * tell eureka server that its alive. This call is also sent after 30 sec (by default). We call this call a
         * heartbeat call.
         * 8. The timing of delta fetch call can be configured via -eureka.client.registry-fetch-interval-seconds
         *and the timing of the heartbeat call be configured via eureka.instance.lease-renewal-interval-in-seconds
         * **/

        /**How Feign client is able to deduce the instance of the service (to be called) only by the name
         * of the app? (basically how feign client works with service discovery mechanism) -
         * 1. Flow is same till step 5 of the above feign client flow.
         * 2. FeignBlockingLoadBalancerClient calls BlockingLoadBalancerClient's execute method which internally calls
         * RoundRobinLoadBalancer (choose method) which in-turn calls DiscoveryClient (DiscoveryClient is an interface,
         * EurekaDiscoveryClient is the impl.)
         * 3. In DiscoveryClient, the getInstances("inventory-service") is called which reads the instances from the local Eureka cache.
         * 4. RoundRobinLoadBalancer reads an instance from the instance list.
         * 5. Call returns to BlockingLoadBalancerClient which calls reconstructURI(instance, originalUri) to re-construct the actual URL
         * (service name is swapped with instance's url/IP -
         * http://inventory-service/stock/42
         *               ↓
         * http://192.168.1.15:8082/stock/42
         * 6. Call goes back to FeignBlockingLoadBalancerClient who builds a new request with the reconstructed URL and passes it
         * to the delegate client, which performs the real HTTP call. The response then goes back through the decoder and is returned
         * to your code as a normal Java object.**/
}
