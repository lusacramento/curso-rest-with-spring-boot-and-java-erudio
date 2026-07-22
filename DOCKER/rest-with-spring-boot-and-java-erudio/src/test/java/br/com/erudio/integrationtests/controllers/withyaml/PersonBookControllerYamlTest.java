package br.com.erudio.integrationtests.controllers.withyaml;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationtests.controllers.withyaml.mapper.YAMLMapper;
import br.com.erudio.integrationtests.dto.PersonBookDTO;
import br.com.erudio.integrationtests.dto.BookDTO;
import br.com.erudio.integrationtests.dto.security.TokenDTO;
import br.com.erudio.integrationtests.mocks.PersonBookMock;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.utils.auth.Authenticator;
import br.com.erudio.utils.specification.Specification;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PersonBookControllerYamlTest extends AbstractIntegrationTest {

    private TokenDTO tokenDto;
    private RequestSpecification specification;
    private YAMLMapper objectMapper;
    private PersonBookDTO person;
    private final Long bookIdForTest = 1L; 

    @BeforeAll
    void setUp() {
        tokenDto = new TokenDTO();
        objectMapper = new YAMLMapper();

        person = PersonBookMock.mockPerson("Male");
        tokenDto = Authenticator.signin();

        RequestSpecification setupSpec = Specification.getSpecificationWithYaml(
                "/api/v1/person",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        person = given(setupSpec)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .accept(MediaType.APPLICATION_YAML_VALUE)
                .body(person, objectMapper)
                .when()
                .post()
                .then()
                .statusCode(201)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .extract()
                .body()
                .as(PersonBookDTO.class, objectMapper);
    }

    @Test
    @Order(1)
    @DisplayName("Should fetch person with empty books list initially using YAML")
    void getPersonWithBooksInitiallyTest() {
        
        specification = Specification.getSpecificationWithYaml(
                "/api/v1/person/" + person.getId() + "/books",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        PersonBookDTO foundPerson = given(specification)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .accept(MediaType.APPLICATION_YAML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .extract()
                .body()
                .as(PersonBookDTO.class, objectMapper);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());
        assertEquals(person.getLastName(), foundPerson.getLastName());
        assertTrue(foundPerson.getBooks() == null || foundPerson.getBooks().isEmpty(),
                "Books list should be empty before association in YAML");
    }

    @Test
    @Order(2)
    @DisplayName("Should link a book to the person successfully via YAML request")
    void addBookToPersonTest() {
        
        RequestSpecification linkSpec = Specification.getSpecificationWithYaml(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        PersonBookDTO updatedPerson = given(linkSpec)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .accept(MediaType.APPLICATION_YAML_VALUE)
                .when()
                .put()
                .then()
                .statusCode(200) 
                .extract()
                .body()
                .as(PersonBookDTO.class, objectMapper);

        
        assertNotNull(updatedPerson);
        assertNotNull(updatedPerson.getBooks());
        assertFalse(updatedPerson.getBooks().isEmpty(), "Books collection should not be empty in the PUT response");

        boolean hasAssociatedBook = updatedPerson.getBooks().stream()
                .anyMatch(b -> b.getId().equals(bookIdForTest));
        assertTrue(hasAssociatedBook, "The PUT response payload must contain the newly associated book ID (1L)");
    }

    @Test
    @Order(3)
    @DisplayName("Should fetch person containing the newly linked book in YAML format")
    void getPersonWithBooksAfterLinkTest() {
        
        PersonBookDTO foundPerson = given(specification)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .accept(MediaType.APPLICATION_YAML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .extract()
                .body()
                .as(PersonBookDTO.class, objectMapper);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());

        
        assertNotNull(foundPerson.getBooks());
        assertEquals(1, foundPerson.getBooks().size());

        BookDTO legacyBook = foundPerson.getBooks().get(0);
        assertEquals(1L, legacyBook.getId());
        assertEquals("Michael C. Feathers", legacyBook.getAuthor());
        assertEquals("Working effectively with legacy code", legacyBook.getTitle());
        assertEquals(49.00, legacyBook.getPrice());
        assertEquals(LocalDate.of(2017, 11, 29), legacyBook.getLaunchDate());
    }

    @Test
    @Order(4)
    @DisplayName("Should remove the book link from person successfully using YAML endpoints")
    void removeBookFromPersonTest() {
        RequestSpecification unlinkSpec = Specification.getSpecificationWithYaml(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        given(unlinkSpec)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .accept(MediaType.APPLICATION_YAML_VALUE)
                .when()
                .delete()
                .then()
                .statusCode(204); 

        
        PersonBookDTO checkPerson = given(specification)
                .contentType(MediaType.APPLICATION_YAML_VALUE)
                .accept(MediaType.APPLICATION_YAML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(PersonBookDTO.class, objectMapper);

        assertTrue(checkPerson.getBooks() == null || checkPerson.getBooks().isEmpty(),
                "The person's book list should be verified as empty in the database via YAML validation");
    }
}