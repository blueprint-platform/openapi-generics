package io.github.blueprintplatform.samples.transportcoverage.consumer;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.blueprintplatform.openapi.generics.contract.envelope.ServiceResponse;
import io.github.blueprintplatform.samples.transportcoverage.client.generated.dto.RegistrationResultDto;
import io.github.blueprintplatform.samples.transportcoverage.client.generated.dto.UploadResultDto;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TransportHttpIT {

  private static final Pattern PRODUCER_PORT = Pattern.compile("Tomcat started on port (\\d+)");

  @TempDir static Path producerDirectory;

  private Process producer;
  private ConfigurableApplicationContext consumer;
  private RestClient http;

  @BeforeAll
  void startApplications() throws IOException, InterruptedException {
    Path producerJar = Path.of(System.getProperty("transport.producer.jar")).toAbsolutePath();
    Path producerLog = producerDirectory.resolve("producer.log");
    // Keep the producer's component scan and dependencies on its own executable classpath.
    producer =
        new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar",
                producerJar.toString(),
                "--server.address=127.0.0.1",
                "--server.port=0",
                "--logging.pattern.console=%msg%n",
                "--logging.level.org.springframework.boot.web.embedded.tomcat.TomcatWebServer=INFO")
            .directory(producerDirectory.toFile())
            .redirectErrorStream(true)
            .redirectOutput(producerLog.toFile())
            .start();

    int producerPort = awaitProducerPort(producerLog);
    consumer =
        new SpringApplicationBuilder(TransportCoverageConsumerApplication.class)
            .run(
                "--server.address=127.0.0.1",
                "--server.port=0",
                "--transport-coverage.api.base-url=http://127.0.0.1:"
                    + producerPort
                    + "/transport-coverage");

    String consumerPort = consumer.getEnvironment().getRequiredProperty("local.server.port");
    var requests = new SimpleClientHttpRequestFactory();
    requests.setConnectTimeout(Duration.ofSeconds(5));
    requests.setReadTimeout(Duration.ofSeconds(10));
    http =
        RestClient.builder()
            .requestFactory(requests)
            .baseUrl("http://127.0.0.1:" + consumerPort + "/transport-coverage-consumer")
            .build();
  }

  @AfterAll
  void stopApplications() throws InterruptedException {
    try {
      if (consumer != null) {
        consumer.close();
      }
    } finally {
      if (producer != null && producer.isAlive()) {
        producer.destroy();
        try {
          if (!producer.waitFor(5, TimeUnit.SECONDS)) {
            producer.destroyForcibly();
            assertThat(producer.waitFor(5, TimeUnit.SECONDS)).isTrue();
          }
        } finally {
          if (producer.isAlive()) {
            producer.destroyForcibly();
          }
        }
      }
    }
  }

  @Test
  void multipartPreservesFileAndJsonMetadata() {
    var response =
        http.post()
            .uri(
                "/transport/multipart?fileName={fileName}&description={description}&category={category}",
                "sample.txt",
                "Résumé + details",
                "contracts")
            .retrieve()
            .toEntity(new ParameterizedTypeReference<ServiceResponse<UploadResultDto>>() {});

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    var envelope = response.getBody();
    assertThat(envelope).isNotNull();
    assertThat(envelope.getMeta()).isNotNull();
    var data = envelope.getData();
    assertThat(data).isNotNull();
    assertThat(data.getFileName()).isEqualTo("sample.txt");
    assertThat(data.getContentType()).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
    assertThat(data.getSize()).isEqualTo((long) "transport-coverage".length());
    assertThat(data.getDescription()).isEqualTo("Résumé + details");
    assertThat(data.getCategory()).isEqualTo("contracts");
  }

  @Test
  void binaryPreservesContentTypeAndBytes() {
    var response =
        http.get()
            .uri("/transport/binary/{documentId}", "receipt-42")
            .retrieve()
            .toEntity(byte[].class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getHeaders().getContentType())
        .isEqualTo(MediaType.APPLICATION_OCTET_STREAM);
    assertThat(response.getBody())
        .containsExactly("transport-coverage:receipt-42".getBytes(StandardCharsets.UTF_8));
  }

  @Test
  void formPreservesEncodedValuesAndGenericPayload() {
    String name = "Café + books";
    String category = "paper & ink";
    var response =
        http.post()
            .uri("/transport/form?name={name}&category={category}", name, category)
            .retrieve()
            .toEntity(new ParameterizedTypeReference<ServiceResponse<RegistrationResultDto>>() {});

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    var envelope = response.getBody();
    assertThat(envelope).isNotNull();
    assertThat(envelope.getMeta()).isNotNull();
    var data = envelope.getData();
    assertThat(data).isNotNull();
    assertThat(data.getName()).isEqualTo(name);
    assertThat(data.getCategory()).isEqualTo(category);
    assertThat(data.getRegistrationId())
        .isEqualTo(
            UUID.nameUUIDFromBytes((name + ":" + category).getBytes(StandardCharsets.UTF_8))
                .toString());
  }

  private int awaitProducerPort(Path producerLog) throws IOException, InterruptedException {
    long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
    while (System.nanoTime() < deadline && producer.isAlive()) {
      var port =
          PRODUCER_PORT.matcher(
              new String(Files.readAllBytes(producerLog), StandardCharsets.UTF_8));
      if (port.find()) {
        return Integer.parseInt(port.group(1));
      }
      producer.waitFor(50, TimeUnit.MILLISECONDS);
    }
    throw new AssertionError(
        "The transport producer did not publish a port:\n" + Files.readString(producerLog));
  }
}
