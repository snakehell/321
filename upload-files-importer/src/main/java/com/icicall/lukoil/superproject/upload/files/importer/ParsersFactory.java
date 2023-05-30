package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Parser;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParsersFactory {

    List<Parser> parsers;

    public Optional<Parser> findParser(FileType fileType) {
        return parsers.stream()
                .filter(p -> p.processedFileType() == fileType)
                .findFirst();
    }
}
