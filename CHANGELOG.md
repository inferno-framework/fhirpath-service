# Changelog

## 0.2.0

### Upgrade notes

The underlying FHIRPath engine was upgraded (HL7 FHIR core `org.hl7.fhir.core` 6.7.10 to 7.0.9).
Some FHIRPath expressions may evaluate differently than in earlier versions on certain edge
cases.

### Changes

- **Java 17.0.21.1** in the Docker image (`eclipse-temurin:17.0.21.1_2-jdk`).
- **Dependency upgrades**: HL7 FHIR core 7.0.9, ucum 1.0.12,
  Jackson 2.23.0, Guava 33.8.0-jre and Jetty 9.4.58, gson 2.15.0 and slf4j-reload4j 2.0.20.
