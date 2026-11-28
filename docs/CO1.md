# CO-1
SOA services expose contracts and endpoints. Booking orchestrates
Booking -> Payment -> Package. Kafka provides asynchronous booking events.
REST uses HTTP/JSON and is lightweight for microservice APIs; SOAP uses XML
and formal WSDL contracts and remains common in enterprise/legacy systems.
SOA emphasizes service reuse/governance; microservices emphasize smaller
bounded contexts and independent deployment/scaling.
Eureka provides discovery and Spring Cloud LoadBalancer supports client-side
load balancing. API Gateway provides a single entry point.
Agile stories:
- view package availability
- book a package
- receive payment result
- monitor service health
