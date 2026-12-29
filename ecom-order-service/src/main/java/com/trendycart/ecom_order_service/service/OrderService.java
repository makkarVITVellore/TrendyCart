package com.trendycart.ecom_order_service.service;

import com.netflix.discovery.DiscoveryClient;
import com.trendycart.ecom_order_service.client.InventoryClient;
import com.trendycart.ecom_order_service.dto.InventoryDto;
import com.trendycart.ecom_order_service.exceptions.CustomClientSideException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderService {

    private final RestTemplate restTemplate;

    private final RestClient restClient;

    private final InventoryClient inventoryClient;

    private final InventoryService inventoryService;
//    public OrderService(RestTemplate restTemplate, RestClient restClient,
//                        InventoryClient inventoryClient) {
//        this.restTemplate = restTemplate;
//        this.restClient = restClient;
//        this.inventoryClient = inventoryClient;
//    }

    public OrderService(RestTemplate restTemplate, RestClient restClient, InventoryService
                        inventoryService, InventoryClient inventoryClient){
        this.restTemplate = restTemplate;
        this.restClient = restClient;
        this.inventoryService = inventoryService;
        this.inventoryClient = inventoryClient;
    }

    public String placeOrder(Long productId){
        //TODO Call inventory service to check stock
        //String url ="http://localhost:8090/inventory/stock/" + productId;
        //String inventoryResponse = restTemplate.getForObject(url, String.class);

        /**REST Client is also a synchronous way of inter-service communication. However, it uses fluent API.
         * Fluent API is a way writing our request via method chaining - this makes the call more readable.
         * Also, RestClient is an interface. We can create its instance via the default way as mentioned under
         * RestClientConfig, or we can customize its creation if we want to add a default base url, custom
         * http message converter, default headers, etc. For that we need to use builder method like this -
         * RestClient customClient = RestClient.builder()
         * 		.requestFactory(new HttpComponentsClientHttpRequestFactory())
         * 		.configureMessageConverters(converters -> converters.addCustomConverter(new MyCustomMessageConverter()))
         * 		.baseUrl("https://example.com")
         * 		.defaultUriVariables(Map.of("variable", "foo"))
         * 		.defaultHeader("My-Header", "Foo")
         * 		.defaultCookie("My-Cookie", "Bar")
         * 		.defaultApiVersion("1.2")
         * 		.apiVersionInserter(ApiVersionInserter.useHeader("API-Version"))
         * 		.requestInterceptor(new MyCustomInterceptor())
         * 		.requestInitializer(new MyCustomInitializer())
         * 		.build();
         */
        String url ="http://localhost:8090/inventorya/stock/{productId}";
//        InventoryDto inventory = restClient.get()
//                .uri(url, productId)
//                .retrieve()
//                .body(InventoryDto.class);

//        return inventory!=null && inventory.getQuantity()>0 ?
//                "Order Placed Successfully": "Product out of Stock!";

        //or we can do -
/**        ResponseEntity<InventoryDto> responseEntity = restClient
                .get()
                .uri(url+"a", productId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, ((request, response) -> {
                    throw new CustomClientSideException(response.getStatusCode(),
                            response.getHeaders());
                }))
                .toEntity( InventoryDto.class); **/

        //benefit of openfeign - our microservice call reduces to a simple method call as compared to
        //long, verbose RestTemplate and REST Client

//        System.out.println("Calling inventory service for productId: " + productId);
        InventoryDto inventoryDto = inventoryService.getInventory(productId);
        int existingQuantity = inventoryDto.getQuantity();
        updateInventory(inventoryDto);
//        System.out.println(responseEntity.getStatusCode());
        return existingQuantity>0 ?
         "Order Placed Successfully":
                "Product out of Stock!";

    }

    private void updateInventory(InventoryDto inventoryDto) {
        inventoryDto.setQuantity(inventoryDto.getQuantity()-1);
        inventoryClient.updateInventory(inventoryDto);
/**     String url = "http://localhost:8090/inventory/add";
        restClient.post()
                .uri(url)
                .body(inventoryDto)
                .retrieve()
                .toBodilessEntity(); **/
    }

    /** As OpenFeign (or Feign Client) is a part of Spring Cloud project, we can easily integrate it with
     *  Spring Cloud Eureka Server. However, with RestTemplate we need to fetch the instances via DiscoveryClient.
     *  So our constructor will look like this -
     *  //add this field first -
     *  private final DiscoveryClient discoveryClient;
     *      public OrderService(RestTemplate restTemplate, RestClient restClient,
     *                         InventoryClient inventoryClient, DiscoveryClient discoveryClient) {
     *         this.restTemplate = restTemplate;
     *         this.restClient = restClient;
     *         this.inventoryClient = inventoryClient;
     *         this.discoveryClient = discoveryClient;
     *     }
     *
     *     Then our placeOrder method will look like -
     *     public String placeOrder(Long productId){
     *     List<ServiceInstance> instances  = discoveryClient.getInstances("ecom-inventory-service");
     *     ServiceInstance instance = instances.get(0);
     *     //Issue with instances.get(0); is if we have multiple instances, we will have manually write Load Balancing
     *     //logic above whereas in case of feign client, its automatically handled (study more about how it happens).
     *     URI uri = instance.getUri();
     *
     *  **/
}
