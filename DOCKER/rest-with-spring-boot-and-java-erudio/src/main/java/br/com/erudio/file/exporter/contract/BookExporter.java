package br.com.erudio.file.exporter.contract;
import br.com.erudio.data.dto.BookDTO;
import org.springframework.core.io.Resource;

import java.util.List;

public interface BookExporter {
    Resource exportBooks(List<BookDTO> books) throws Exception;
}
