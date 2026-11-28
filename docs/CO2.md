# CO-2
Threats: unauthorized access, token theft/invalid tokens, broken authorization,
CORS mistakes, plaintext traffic, exposed endpoints, invalid input.

Controls demonstrated:
JWT bearer authentication, stateless Spring Security, protected write
operations, CORS allow-list and limited actuator exposure.

TLS/SSL production guidance:
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=<secret>
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=voyagecraft

Security tests:
valid/invalid login, missing JWT, malformed JWT, protected endpoint checks,
CORS checks and HTTPS verification.

Agile security tasks:
JWT, authorization, CORS, TLS, authentication tests, authorization tests,
security sprint demo.
