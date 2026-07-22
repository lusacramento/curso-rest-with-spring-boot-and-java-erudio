package br.com.erudio.integrationtests.mocks;

import br.com.erudio.integrationtests.dto.BookDTO;
import br.com.erudio.integrationtests.dto.PersonBookDTO;
import br.com.erudio.model.Book;

public class PersonBookMock {
    public static PersonBookDTO mockPerson(String gender) {
        PersonBookDTO mockedPerson = new PersonBookDTO();
        switch (gender) {
            case "Male":
                mockedPerson.setFirstName("Richard");
                mockedPerson.setLastName("Stallman");
                mockedPerson.setAddress("New York City - New York - USA");
                mockedPerson.setGender("male");
                mockedPerson.setEnabled(true);
                mockedPerson.setPhotoUrl("https://wikipidia.com/richard_stallman");
                mockedPerson.setProfileUrl("https://pub.erudio.com.br/photo/rischard_stallman");

                mockedPerson.getBooks().add(getMockedBook("Male"));
                break;
            case "Female":
                mockedPerson.setFirstName("Jenifer");
                mockedPerson.setLastName("Lorrane");
                mockedPerson.setAddress("Paris - France");
                mockedPerson.setGender("female");
                mockedPerson.setEnabled(true);
                mockedPerson.setPhotoUrl("https://wikipidia.com/jenifer_lorrane");
                mockedPerson.setProfileUrl("https://wikipidia.com/photo/jenifer_lorrane");
                mockedPerson.getBooks().add(getMockedBook("Female"));

                break;
            case null, default:
                throw new RuntimeException("Gender is null or not informed!");
        }
        return mockedPerson;
    }

    private static BookDTO getMockedBook(String gender) {
        var mockedBook = BookMock.mockBook();

        switch (gender) {
            case "Male":
                mockedBook.setId(9999999L);
                break;

            case "Female":
                mockedBook.setId(9999998L);
                break;

            case null, default:
                throw new RuntimeException("Gender is null or not informed!");
        }

        return mockedBook;
    }
}