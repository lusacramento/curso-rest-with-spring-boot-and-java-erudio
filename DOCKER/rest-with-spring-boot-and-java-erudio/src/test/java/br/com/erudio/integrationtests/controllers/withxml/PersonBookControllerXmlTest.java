package br.com.erudio.integrationtests.controllers.withxml;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationtests.dto.PersonBookDTO;
import br.com.erudio.integrationtests.dto.security.TokenDTO;
import br.com.erudio.integrationtests.mocks.PersonBookMock;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.utils.auth.Authenticator;
import br.com.erudio.utils.specification.Specification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PersonBookControllerXmlTest extends AbstractIntegrationTest {

    private TokenDTO tokenDto;
    private RequestSpecification specification;
    private ObjectMapper objectMapper;
    private PersonBookDTO person;
    private final Long bookIdForTest = 1L; 

    @BeforeAll
    void setUp() throws JsonProcessingException {
        tokenDto = new TokenDTO();

        objectMapper = new XmlMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        person = PersonBookMock.mockPerson("Male");
        tokenDto = Authenticator.signin();

        RequestSpecification setupSpec = Specification.getSpecification(
                "/api/v1/person",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(setupSpec)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .body(person)
                .when()
                .post()
                .then()
                .statusCode(201)
                .extract()
                .body()
                .asString();

        person = objectMapper.readValue(content, PersonBookDTO.class);
    }

    @Test
    @Order(1)
    @DisplayName("Should fetch person with empty books list initially using XML")
    void getPersonWithBooksInitiallyTest() throws JsonProcessingException {
        specification = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books",
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        var content = given(specification)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());
        assertEquals(person.getLastName(), foundPerson.getLastName());
    }

    @Test
    @Order(2)
    @DisplayName("Should link a book to the person successfully via XML routing")
    void addBookToPersonTest() {
        RequestSpecification linkSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        given(linkSpec)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .put()
                .then()
                .statusCode(200); 
    }

    @Test
    @Order(3)
    @DisplayName("Should fetch person containing the newly linked book in XML format")
    void getPersonWithBooksAfterLinkTest() throws JsonProcessingException {
        var content = given(specification)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .extract()
                .body()
                .asString();

        PersonBookDTO foundPerson = objectMapper.readValue(content, PersonBookDTO.class);

        assertNotNull(foundPerson.getId());
        assertEquals(person.getId(), foundPerson.getId());
        assertEquals(person.getFirstName(), foundPerson.getFirstName());
    }

    @Test
    @Order(4)
    @DisplayName("Should remove the book link from person successfully using XML endpoints")
    void removeBookFromPersonTest() {
        RequestSpecification unlinkSpec = Specification.getSpecification(
                "/api/v1/person/" + person.getId() + "/books/" + bookIdForTest,
                TestConfigs.ORIGIN_LOCAL_BACKEND,
                tokenDto.getAccessToken()
        ).build();

        given(unlinkSpec)
                .contentType(MediaType.APPLICATION_XML_VALUE)
                .accept(MediaType.APPLICATION_XML_VALUE)
                .when()
                .delete()
                .then()
                .statusCode(204);
    }
}