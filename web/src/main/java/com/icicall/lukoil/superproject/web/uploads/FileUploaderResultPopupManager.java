package com.icicall.lukoil.superproject.web.uploads;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
@ViewScoped
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileUploaderResultPopupManager {

    final List<FileUploadResult> uploadResults = new ArrayList<>();

    public void showResults(FileUploadResult uploadResult) {
        showResults(List.of(uploadResult));
    }

    public void showResults(Collection<FileUploadResult> uploadResults) {
        this.uploadResults.clear();
        this.uploadResults.addAll(uploadResults);
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('fileUploaderResultPopup')).open();");
    }
}
