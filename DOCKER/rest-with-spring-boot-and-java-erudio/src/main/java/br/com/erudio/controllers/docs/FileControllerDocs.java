package br.com.erudio.controllers.docs;

import br.com.erudio.data.dto.UploadFileResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "File Endpoint")
public interface FileControllerDocs {

    @Operation(summary = "List all public files",
            description = "Retrieve details and download URLs for all publicly shared files",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200"),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    List<UploadFileResponseDTO> findAllPublicFiles();

    @Operation(summary = "List private files for a user",
            description = "Retrieve details and download URLs for private files belonging to the specified user",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200"),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    List<UploadFileResponseDTO> findAllPrivateFiles(@PathVariable("idUser") Long idUser);

    @Operation(summary = "Download a public file",
            description = "Download a file from shared public folder",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200",
                            content = { @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE) }),
                    @ApiResponse(description = "No Content", responseCode = "204", content = @Content),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    ResponseEntity<Resource> downloadPublicFile(String fileName, HttpServletRequest request) throws IOException;

    @Operation(summary = "Download a private file",
            description = "Download a file from user-specific private folder",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200",
                            content = { @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE) }),
                    @ApiResponse(description = "No Content", responseCode = "204", content = @Content),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    ResponseEntity<Resource> downloadPrivateFile(Long idUser, String fileName, HttpServletRequest request) throws IOException;

    @Operation(summary = "Upload a single public file",
            description = "Upload a single file to shared public folder",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200"),
                    @ApiResponse(description = "No Content", responseCode = "204", content = @Content),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    UploadFileResponseDTO uploadPublicFile(Long idUser, MultipartFile file);

    @Operation(summary = "Upload a single private file",
            description = "Upload a single file to user-specific private folder",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200"),
                    @ApiResponse(description = "No Content", responseCode = "204", content = @Content),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    UploadFileResponseDTO uploadPrivateFile(Long idUser, MultipartFile file);

    @Operation(summary = "Upload multiple public files",
            description = "Upload multiple files to shared public folder",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200"),
                    @ApiResponse(description = "No Content", responseCode = "204", content = @Content),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    List<UploadFileResponseDTO> uploadMultiplePublicFiles(Long idUser, MultipartFile[] files);

    @Operation(summary = "Upload multiple private files",
            description = "Upload multiple files to user-specific private folder",
            tags = "File",
            responses = {
                    @ApiResponse(description = "Success", responseCode = "200"),
                    @ApiResponse(description = "No Content", responseCode = "204", content = @Content),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    List<UploadFileResponseDTO> uploadMultiplePrivateFiles(Long idUser, MultipartFile[] files);

    @Operation(summary = "Delete a file",
            description = "Deletes the file record from the database and removes the physical file from the disk. Only the file owner can perform this action.",
            tags = "File",
            responses = {
                    @ApiResponse(description = "No Content (Successfully Deleted)", responseCode = "204"),
                    @ApiResponse(description = "Bad Request", responseCode = "400", content = @Content),
                    @ApiResponse(description = "Unauthorized", responseCode = "401", content = @Content),
                    @ApiResponse(description = "Not Found", responseCode = "404", content = @Content),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500", content = @Content)
            }
    )
    ResponseEntity<Void> deleteFile(Long idUser, String fileName);

}
