package br.com.erudio.controllers;

import br.com.erudio.controllers.docs.FileControllerDocs;
import br.com.erudio.data.dto.UploadFileResponseDTO;
import br.com.erudio.exception.handler.FileNotFoundException;
import br.com.erudio.model.Book;
import br.com.erudio.model.UploadFile;
import br.com.erudio.services.FileStorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static br.com.erudio.mapper.ObjectMapper.parseObject;

@RestController
@RequestMapping("/api/file")
public class FileController implements FileControllerDocs {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private FileStorageService service;

    @GetMapping("/public")
    @Override
    public List<UploadFileResponseDTO> findAllPublicFiles() {
        return service.findAllPublicFiles();
    }

    @GetMapping("/private/{idUser}")
    @Override
    public List<UploadFileResponseDTO> findAllPrivateFiles(@PathVariable("idUser") Long idUser) {
        return service.findAllPrivateFilesUser(idUser);
    }

    @GetMapping("/download/public/{fileName:.+}")
    @Override
    public ResponseEntity<Resource> downloadPublicFile(@PathVariable String fileName, HttpServletRequest request) throws IOException {
        Resource resource = service.loadFileAsResource(null, fileName, true);
        return buildDownloadResponse(resource, request);
    }

    @GetMapping("/download/private/{idUser}/{fileName:.+}")
    @Override
    public ResponseEntity<Resource> downloadPrivateFile(
            @PathVariable("idUser") Long idUser,
            @PathVariable("fileName") String fileName, // Certifique-se de que o @PathVariable combine com o nome do parâmetro
            HttpServletRequest request) throws IOException {

        Resource resource = service.loadFileAsResource(idUser, fileName, false);
        return buildDownloadResponse(resource, request);
    }

    @PostMapping("/upload/public/{idUser}")
    @Override
    public UploadFileResponseDTO uploadPublicFile(@PathVariable("idUser") Long idUser, @RequestParam("file") MultipartFile file) {
        String fileName = service.storeFile(idUser, file, true); // true = público

        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/file/download/public/")
                .path(fileName)
                .toUriString();

        UploadFileResponseDTO fileData = new UploadFileResponseDTO(fileName, fileDownloadUri, file.getContentType(), file.getSize());
        return service.saveData(idUser, fileData, true);
    }

    @PostMapping("/upload/private/{idUser}")
    @Override
    public UploadFileResponseDTO uploadPrivateFile(@PathVariable("idUser") Long idUser, @RequestParam("file") MultipartFile file) {
        var fileName = service.storeFile(idUser, file, false);
        var fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/file/download/private/")
                .path(idUser + "/")
                .path(fileName)
                .toUriString();

        var fileData = new UploadFileResponseDTO(fileName, fileDownloadUri, file.getContentType(), file.getSize());

        return service.saveData(idUser, fileData, false);
    }

    @PostMapping("/uploadMultiple/public/{idUser}")
    @Override
    public List<UploadFileResponseDTO> uploadMultiplePublicFiles(@PathVariable("idUser") Long idUser, @RequestParam("files") MultipartFile[] files) {
        return Arrays.stream(files)
                .map(file -> this.uploadPublicFile(idUser, file))
                .collect(Collectors.toList());
    }

    @PostMapping("/uploadMultiple/private/{idUser}")
    @Override
    public List<UploadFileResponseDTO> uploadMultiplePrivateFiles(@PathVariable("idUser") Long idUser, @RequestParam("files") MultipartFile[] files) {
        return Arrays.stream(files)
                .map(file -> this.uploadPrivateFile(idUser, file))
                .collect(Collectors.toList());
    }

    @DeleteMapping("/delete/{idUser}/{fileName:.+}")
    @Override
    public ResponseEntity<Void> deleteFile(@PathVariable("idUser") Long idUser, @PathVariable("fileName") String fileName) {
        service.deleteFile(idUser, fileName);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<Resource> buildDownloadResponse(Resource resource, HttpServletRequest request) throws IOException {
        String contentType;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
        } catch (Exception e) {
            String errorMessage = "Could not determine file type!";
            logger.error(errorMessage);
            throw new FileNotFoundException(errorMessage, e);
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
