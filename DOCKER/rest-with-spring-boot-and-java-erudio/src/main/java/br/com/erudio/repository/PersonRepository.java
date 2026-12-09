package br.com.erudio.repository;

import br.com.erudio.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long>{

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Person p SET p.enabled = false WHERE  p.id = :id")
    void disablePerson(@Param("id") Long id);

    @Query("SELECT p FROM Person p WHERE  p.firstName LIKE LOWER(CONCAT ('%', :firstName, '%'))")
    Page<Person> findByName(@Param("firstName") String firstName, Pageable pageable);

    @Query("SELECT p FROM Person p LEFT JOIN FETCH p.books WHERE p.id =:id")
    Optional<Person> findByIdWithBooks(@Param("id") Long id);
}
