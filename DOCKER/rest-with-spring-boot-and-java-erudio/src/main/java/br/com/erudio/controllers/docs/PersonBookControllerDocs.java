package br.com.erudio.controllers.docs;

import br.com.erudio.data.dto.PersonBookDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;

public interface PersonBookControllerDocs {

    @Operation(
            summary = "Finds all books linked to a person",
            description = "Retrieves the person data along with their complete list of associated books in a single query."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = PersonBookDTO.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Person Not Found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content)
    })
    ResponseEntity<PersonBookDTO> getPersonWithBooks(
            @Parameter(description = "The unique ID of the person", required = true) Long personId
    );

    @Operation(
            summary = "Associates a book to a person",
            description = "Creates a link between a specific person and a specific book in the association table. This operation is idempotent."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = PersonBookDTO.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Person or Book Not Found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content)
    })
    ResponseEntity<PersonBookDTO> addBookToPerson(
            @Parameter(description = "The unique ID of the person", required = true) Long personId,
            @Parameter(description = "The unique ID of the book to be added", required = true) Long bookId
    );

    @Operation(
            summary = "Removes a book association from a person",
            description = "Deletes the link between the specific person and the specific book from the association table."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "No Content (Association successfully removed)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Person or Book Not Found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content)
    })
    ResponseEntity<Void> removeBookFromPerson(
            @Parameter(description = "The unique ID of the person", required = true) Long personId,
            @Parameter(description = "The unique ID of the book to be removed", required = true) Long bookId
    );
}
