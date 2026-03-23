package ru.netology.SpringBootDemoApp;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SpringBootDemoAppApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    // Контейнер для dev-образа
    private static GenericContainer<?> devContainer;
    // Контейнер для prod-образа
    private static GenericContainer<?> prodContainer;

    @BeforeAll
    public static void setUp() {
        // Запуск контейнера для dev
        devContainer = new GenericContainer<>("devapp:latest") // Название образа, который вы собрали
                .withExposedPorts(8080);
        devContainer.start();

        // Запуск контейнера для prod
        prodContainer = new GenericContainer<>("prodapp:latest")
                .withExposedPorts(8081);
        prodContainer.start();
    }

    @AfterAll
    public static void tearDown() {
        if (devContainer != null) {
            devContainer.stop();
        }
        if (prodContainer != null) {
            prodContainer.stop();
        }
    }

    @Test
    public void testDevProfile() {
        int port = devContainer.getFirstMappedPort();
        String url = "http://localhost:" + port + "/profile";

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        System.out.println("Dev profile response: " + response.getBody());

        // Проверка ответа
        assertEquals("Current profile is dev", response.getBody());
    }

    @Test
    public void testProdProfile() {
        int port = prodContainer.getFirstMappedPort();
        String url = "http://localhost:" + port + "/profile";

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        System.out.println("Prod profile response: " + response.getBody());

        // Проверка ответа
        assertEquals("Current profile is production", response.getBody());
    }
}
