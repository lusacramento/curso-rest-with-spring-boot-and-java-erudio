package br.com.erudio.repository;

import br.com.erudio.model.UploadFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<UploadFile, Long>{
    Optional<UploadFile> findByFileName(String fileName);
    List<UploadFile> findByIsPublicTrue();
    List<UploadFile> findByUserIdAndIsPublicFalse(Long userId);
}
