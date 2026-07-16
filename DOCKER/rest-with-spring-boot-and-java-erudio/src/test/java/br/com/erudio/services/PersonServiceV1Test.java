package br.com.erudio.services;

import br.com.erudio.data.dto.v1.PersonDTOV1;
import br.com.erudio.exception.RequiredObjectIsNullException;
import br.com.erudio.model.Person;
import br.com.erudio.repository.PersonRepository;
import br.com.erudio.utils.mocks.MockPerson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.web.HateoasPageableHandlerMethodArgumentResolver;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
class PersonServiceV1Test {
    MockPerson input;

    @InjectMocks
    private PersonServiceV1 service;

    @Mock
    PersonRepository repository;

    @Mock
    PagedResourcesAssembler<PersonDTOV1> assembler;


    @BeforeEach
    void setUp() {
        input = new MockPerson();
    }

    @Test
    void findById() {
        Person person = input.mockEntity(1);
        person.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(person));

        var result =  service.findById(1L);
        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getLinks());

        var links = result.getLinks();

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("self")
                && link.getHref().endsWith("/api/v1/person/1")
                && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("findAll")
                        && link.getHref().endsWith("/api/v1/person?page=0&size=12&direction=asc")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("create")
                        && link.getHref().endsWith("/api/v1/person")
                        && "POST".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("update")
                        && link.getHref().endsWith("/api/v1/person")
                        && "PUT".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("delete")
                        && link.getHref().endsWith("/api/v1/person/1")
                        && "DELETE".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("exportPage")
                        && link.getHref().endsWith("/api/v1/person/exportPage?page=0&size=12&direction=asc")
                        && "GET".equals(link.getType())
                        && Objects.equals(link.getTitle(), "Export People")
                )
        );

        assertEquals("First Name Test1", result.getFirstName());
        assertEquals("Last Name Test1", result.getLastName());
        assertEquals("Address Test1", result.getAddress());
        assertEquals("Female", result.getGender());
        assertFalse(result.getEnabled());
        assertEquals("https://wikipedia.com/fullname1", result.getProfileUrl());
        assertEquals("https://wikipedia.com/photo_fullname1", result.getPhotoUrl());
    }

    @Test
    void findByNameTest(){
        Person person = input.mockEntity(1);
        Pageable pageable = PageRequest.of(0, 3, Sort.by(Sort.Direction.ASC, "firstName"));

        Page<Person> page = mock(Page.class);
        List<Person> persons = List.of(person);
        lenient().when(page.getContent()).thenReturn(persons);

        when(repository.findByName("alb", pageable)).thenReturn(page);

        PersonDTOV1 dto = input.mockDTO(1);
        // Assume links are added, or skip link checks for simplicity
        EntityModel<PersonDTOV1> entityModel = EntityModel.of(dto);
        PagedModel<EntityModel<PersonDTOV1>> pagedModel = mock(PagedModel.class);
        when(pagedModel.getContent()).thenReturn(List.of(entityModel));
        lenient().when(assembler.toModel(any(), any(Link.class))).thenReturn(pagedModel);

        var result = service.findByName("alb", pageable);
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertEquals(1, result.getContent().size());

        var em = result.getContent().iterator().next();
        var d = em.getContent();
        assertNotNull(d);
        assertEquals("First Name Test1", d.getFirstName());
        assertEquals("Last Name Test1", d.getLastName());
        assertEquals("Address Test1", d.getAddress());
        assertEquals("Female", d.getGender());
        assertTrue(d.getEnabled());
        assertEquals("https://wikipedia.com/fullname1", d.getProfileUrl());
        assertEquals("https://wikipedia.com/photo_fullname1", d.getPhotoUrl());
    }

    @Test
    void testCreateWithNullPerson(){
        Exception exception = assertThrows(RequiredObjectIsNullException.class,
                () -> {
                    service.create(null);
                });

        String expectedMessage = "It is not allowed to persist a null object";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void create() {
        Person persisted = input.mockEntity(1);
        persisted.setId(1L);

        PersonDTOV1 dto = input.mockDTO(1);

        when(repository.save(any(Person.class))).thenReturn(persisted);

        var result = service.create(dto);
        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getLinks());
        
        var links = result.getLinks();

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("self")
                        && link.getHref().endsWith("/api/v1/person/1")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("findAll")
                        && link.getHref().endsWith("/api/v1/person?page=0&size=12&direction=asc")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("create")
                        && link.getHref().endsWith("/api/v1/person")
                        && "POST".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("update")
                        && link.getHref().endsWith("/api/v1/person")
                        && "PUT".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("delete")
                        && link.getHref().endsWith("/api/v1/person/1")
                        && "DELETE".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("exportPage")
                        && link.getHref().endsWith("/api/v1/person/exportPage?page=0&size=12&direction=asc")
                        && "GET".equals(link.getType())
                        && Objects.equals(link.getTitle(), "Export People")
                )
        );

        assertEquals("First Name Test1", result.getFirstName());
        assertEquals("Last Name Test1", result.getLastName());
        assertEquals("Address Test1", result.getAddress());
        assertEquals("Female", result.getGender());
        assertFalse(result.getEnabled());
        assertEquals("https://wikipedia.com/fullname1", result.getProfileUrl());
        assertEquals("https://wikipedia.com/photo_fullname1", result.getPhotoUrl());
    }

    @Test
    void testUpdateWithNullPerson(){
        Exception exception = assertThrows(RequiredObjectIsNullException.class,
                () -> {
                    service.update(null);
                });

        String expectedMessage = "It is not allowed to persist a null object";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void update() {
        Person person = input.mockEntity(1);
        Person persisted = person;
        persisted.setId(1L);

        PersonDTOV1 dto = input.mockDTO(1);
        when(repository.findById(1L)).thenReturn(Optional.of(person));
        when(repository.save(person)).thenReturn(persisted);

        var result = service.update(dto);
        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getLinks());

        var links = result.getLinks();
        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("self")
                        && link.getHref().endsWith("/api/v1/person/1")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("findAll")
                        && link.getHref().endsWith("/api/v1/person?page=0&size=12&direction=asc")
                        && "GET".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("create")
                        && link.getHref().endsWith("/api/v1/person")
                        && "POST".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("update")
                        && link.getHref().endsWith("/api/v1/person")
                        && "PUT".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("delete")
                        && link.getHref().endsWith("/api/v1/person/1")
                        && "DELETE".equals(link.getType())
                )
        );

        assertTrue(links.stream()
                .anyMatch(link -> link.getRel().value().equals("exportPage")
                        && link.getHref().endsWith("/api/v1/person/exportPage?page=0&size=12&direction=asc")
                        && "GET".equals(link.getType())
                        && Objects.equals(link.getTitle(), "Export People")
                )
        );

        assertEquals("First Name Test1", result.getFirstName());
        assertEquals("Last Name Test1", result.getLastName());
        assertEquals("Address Test1", result.getAddress());
        assertEquals("Female", result.getGender());
        assertTrue(result.getEnabled());
        assertEquals("https://wikipedia.com/fullname1", result.getProfileUrl());
        assertEquals("https://wikipedia.com/photo_fullname1", result.getPhotoUrl());
    }

    @Test
    void delete() {
        Person person = input.mockEntity(1);
        person.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(person));

        service.delete(1L);
        verify(repository, times(1)).findById(anyLong());
        verify(repository, times(1)).delete(any(Person.class));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findAll() {
        List<Person> list = input.mockEntityList();
        Page<Person> page = new PageImpl<>(list);

        when(repository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResourcesAssembler<Person> realAssembler = new PagedResourcesAssembler<>(
                new HateoasPageableHandlerMethodArgumentResolver(),
                UriComponentsBuilder.fromUriString("http://localhost/api").build()
        );

        org.springframework.test.util.ReflectionTestUtils.setField(service, "assembler", realAssembler);

        Pageable pageable = PageRequest.of(0, 12, Sort.by(Sort.Direction.ASC, "firstName"));
        var people = service.findAll(pageable);

        assertNotNull(people);
        assertNotNull(people.getContent());
        assertFalse(people.getContent().isEmpty());

        List<EntityModel<PersonDTOV1>> peopleList = people.getContent().stream().toList();

        var firstPerson = peopleList.getFirst().getContent();

        assertNotNull(firstPerson);
        assertNotNull(firstPerson.getLinks());

        assertEquals("First Name Test0", firstPerson.getFirstName());
        assertEquals("Last Name Test0", firstPerson.getLastName());
        assertEquals("Address Test0", firstPerson.getAddress());
        assertEquals("Male", firstPerson.getGender());

        var linksOfFirstPerson = firstPerson.getLinks();

        var selfLink = linksOfFirstPerson.getLink("self");
        assertTrue(selfLink.isPresent(), "Link 'self' não encontrado");
        assertTrue(selfLink.get().getHref().endsWith("/api/v1/person/0"));

        var findAllLink = linksOfFirstPerson.getLink("findAll");
        assertTrue(findAllLink.isPresent(), "Link 'findAll' não encontrado");
        assertTrue(findAllLink.get().getHref().contains("/api/v1/person?page="));

        var createLink = linksOfFirstPerson.getLink("create");
        assertTrue(createLink.isPresent(), "Link 'create' não encontrado");
        assertTrue(createLink.get().getHref().endsWith("/api/v1/person"));

        var updateLink = linksOfFirstPerson.getLink("update");
        assertTrue(updateLink.isPresent(), "Link 'update' não encontrado");
        assertTrue(updateLink.get().getHref().endsWith("/api/v1/person"));

        var deleteLink = linksOfFirstPerson.getLink("delete");
        assertTrue(deleteLink.isPresent(), "Link 'delete' não encontrado");
        assertTrue(deleteLink.get().getHref().endsWith("/api/v1/person/0"));

        var fourthPerson = peopleList.get(3).getContent();

        assertNotNull(fourthPerson);
        assertNotNull(fourthPerson.getId());
        assertNotNull(fourthPerson.getLinks());

        assertEquals("First Name Test3", fourthPerson.getFirstName());
        assertEquals("Last Name Test3", fourthPerson.getLastName());
        assertEquals("Address Test3", fourthPerson.getAddress());
        assertEquals("Female", fourthPerson.getGender());


        var linksOfFourthPerson = fourthPerson.getLinks();

        var selfLink4 = linksOfFourthPerson.getLink("self");
        assertTrue(selfLink4.isPresent(), "Link 'self' não encontrado");
        assertTrue(selfLink4.get().getHref().endsWith("/api/v1/person/3"));

        var findAllLink4 = linksOfFourthPerson.getLink("findAll");
        assertTrue(findAllLink4.isPresent(), "Link 'findAll' não encontrado");
        assertTrue(findAllLink4.get().getHref().contains("/api/v1/person?page="));

        var createLink4 = linksOfFourthPerson.getLink("create");
        assertTrue(createLink4.isPresent(), "Link 'create' não encontrado");
        assertTrue(createLink4.get().getHref().endsWith("/api/v1/person"));

        var updateLink4 = linksOfFourthPerson.getLink("update");
        assertTrue(updateLink4.isPresent(), "Link 'update' não encontrado");
        assertTrue(updateLink4.get().getHref().endsWith("/api/v1/person"));

        var deleteLink4 = linksOfFourthPerson.getLink("delete");
        assertTrue(deleteLink4.isPresent(), "Link 'delete' não encontrado");
        assertTrue(deleteLink4.get().getHref().endsWith("/api/v1/person/3"));

        var seventhPerson = peopleList.get(6).getContent();

        assertNotNull(seventhPerson);
        assertNotNull(seventhPerson.getId());
        assertNotNull(seventhPerson.getLinks());

        assertEquals("First Name Test6", seventhPerson.getFirstName());
        assertEquals("Last Name Test6", seventhPerson.getLastName());
        assertEquals("Address Test6", seventhPerson.getAddress());
        assertEquals("Male", seventhPerson.getGender());

        var linksOfSeventhPerson = seventhPerson.getLinks();

        var selfLink7 = linksOfSeventhPerson.getLink("self");
        assertTrue(selfLink7.isPresent(), "Link 'self' não encontrado");
        assertTrue(selfLink7.get().getHref().endsWith("/api/v1/person/6"));

        var findAllLink7 = linksOfSeventhPerson.getLink("findAll");
        assertTrue(findAllLink7.isPresent(), "Link 'findAll' não encontrado");
        assertTrue(findAllLink7.get().getHref().contains("/api/v1/person?page="));

        var createLink7 = linksOfSeventhPerson.getLink("create");
        assertTrue(createLink7.isPresent(), "Link 'create' não encontrado");
        assertTrue(createLink7.get().getHref().endsWith("/api/v1/person"));

      var updateLink7 = linksOfSeventhPerson.getLink("update");
        assertTrue(updateLink7.isPresent(), "Link 'update' não encontrado");
        assertTrue(updateLink7.get().getHref().endsWith("/api/v1/person"));

     var deleteLink7 = linksOfSeventhPerson.getLink("delete");
        assertTrue(deleteLink7.isPresent(), "Link 'delete' não encontrado");
        assertTrue(deleteLink7.get().getHref().endsWith("/api/v1/person/6"));

    }

    @Test
    void countTest(){
        when(repository.count()).thenReturn(9L);
        var count = service.count();
        assertEquals(9, count);
    }
}