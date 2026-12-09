package br.com.erudio.services;

import br.com.erudio.config.FileStorageConfig;
import br.com.erudio.data.dto.UploadFileResponseDTO;
import br.com.erudio.exception.handler.FileNotFoundException;
import br.com.erudio.exception.handler.FileStorageException;
import br.com.erudio.model.Book;
import br.com.erudio.model.UploadFile;
import br.com.erudio.model.User;
import br.com.erudio.repository.FileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

import static br.com.erudio.mapper.ObjectMapper.parseObject;

@Service
public class FileStorageService {
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    private final Path fileStorageLocation;

    @Autowired
    private FileRepository repository;

    @Autowired
    public FileStorageService(FileStorageConfig fileStorageConfig) {

        Path path = Paths.get(
                        fileStorageConfig
                                .getUploadDir()
                )
                .toAbsolutePath()
                .normalize();
        this.fileStorageLocation = path;

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception e) {
            String errorMessage = "Could not create the directory where files will be stored!";
            logger.error(errorMessage);
            throw new FileStorageException(errorMessage, e);
        }
    }

    private Path getTargetDirectory(Long idUser, boolean isPublic) throws Exception {
        Path targetPath = isPublic
                ? this.fileStorageLocation.resolve("public").normalize()
                : this.fileStorageLocation.resolve(String.valueOf(idUser)).normalize();

        Files.createDirectories(targetPath);
        return targetPath;
    }

    public String storeFile(Long idUser, MultipartFile file, boolean isPublic) {
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            if(fileName.contains("..")){
                throw new FileStorageException("Sorry! File name contains an invalid path sequence " + fileName);
            }
            Path uploadStorageLocation = getTargetDirectory(idUser, isPublic);

            logger.info("Saving File on Disk (" + (isPublic ? "public" : "private for user " + idUser) + ")...");
            Path targetLocation = uploadStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (Exception e) {
            String errorMessage = "Could not store file " + fileName + ". Please try Again!";
            logger.error(errorMessage);
            throw new FileStorageException(errorMessage);
        }
    }

    public Resource loadFileAsResource(Long idUser, String fileName, boolean isPublic) {
        try {
            UploadFile uploadInfo = repository.findByFileName(fileName)
                    .orElseThrow(() -> new FileNotFoundException("Arquivo não encontrado no sistema: " + fileName));

            if (isPublic) {
                if (!uploadInfo.getPublic()) {
                    throw new FileStorageException("Este arquivo é privado e não pode ser acessado publicamente.");
                }
            } else {
                if (!uploadInfo.getUser().getId().equals(idUser)) {
                    throw new FileStorageException("Acesso negado. Você não tem permissão para baixar este arquivo.");
                }
            }

            Path uploadStorageLocation = isPublic
                    ? this.fileStorageLocation.resolve("public").normalize()
                    : this.fileStorageLocation.resolve(String.valueOf(uploadInfo.getUser().getId())).normalize();

            Path filePath = uploadStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new FileNotFoundException("O arquivo físico não foi encontrado no disco.");
            }
        } catch (Exception e) {
            logger.error("Erro ao carregar o arquivo: " + fileName, e);
            throw new FileNotFoundException("Não foi possível processar o download do arquivo.", e);
        }
    }


    @Transactional
    public UploadFileResponseDTO saveData(Long idUser, UploadFileResponseDTO fileDto, boolean isPublic) {
        try {
            logger.info("Saving File Data...");
            UploadFile entity = parseObject(fileDto, UploadFile.class);

            User userProxy = new User();
            userProxy.setId(idUser);
            entity.setUser(userProxy);
            entity.setPublic(isPublic);

            UploadFile savedEntity = repository.save(entity);
            return parseObject(savedEntity, UploadFileResponseDTO.class);
        }  catch (Exception e) {
            String errorMessage = "O arquivo foi salvo em disco mas não foi possível salvar seu dados";
            logger.error(errorMessage, e);
            throw new FileNotFoundException(errorMessage, e);
        }
    }

    @Transactional(readOnly = true)
    public List<UploadFileResponseDTO> findAllPublicFiles() {
        logger.info("Listing all public files...");
        List<UploadFile> publicFiles = repository.findByIsPublicTrue();

        return publicFiles.stream()
                .map(entity -> parseObject(entity, UploadFileResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UploadFileResponseDTO> findAllPrivateFilesUser(Long idUser) {
        logger.info("Listing private files for user " + idUser + "...");
        List<UploadFile> privateFiles = repository.findByUserIdAndIsPublicFalse(idUser);

        return privateFiles.stream()
                .map(entity -> parseObject(entity, UploadFileResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteFile(Long idUser, String fileName) {
        logger.info("Attempting to delete file: " + fileName + " for user: " + idUser);

        UploadFile uploadInfo = repository.findByFileName(fileName)
                .orElseThrow(() -> new FileNotFoundException("Arquivo não encontrado no banco de dados: " + fileName));

        if (!uploadInfo.getUser().getId().equals(idUser)) {
            throw new FileStorageException("Acesso negado. Você não tem permissão para deletar este arquivo.");
        }

        repository.delete(uploadInfo);

        Path uploadStorageLocation = uploadInfo.getPublic()
                ? this.fileStorageLocation.resolve("public").normalize()
                : this.fileStorageLocation.resolve(String.valueOf(idUser)).normalize();

        Path filePath = uploadStorageLocation.resolve(fileName).normalize();

        try {
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("File physically deleted from disk: " + filePath);
            } else {
                logger.warn("File record removed from DB, but physical file did not exist on disk: " + filePath);
            }
        } catch (IOException e) {
            throw new FileStorageException("Não foi possível excluir o arquivo físico do disco. Operação abortada.", e);
        }
    }
}
