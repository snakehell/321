package com.icicall.lukoil.superproject.web.dictionaries.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses.MaterialTechnicalResourceClassService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.primefaces.model.TreeNode;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDocumentType.DICTIONARY;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component("mtrManager")
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaterialTechnicalResourceManager {

    final MaterialTechnicalResourceService mtrService;
    final MaterialTechnicalResourceClassService mtrClassService;
    final MaterialTechnicalResourceTreeBuilder mtrTreeBuilder;

    @Getter
    @Setter
    TreeNode mtrsTreeNode;
    @Getter
    @Setter
    TreeNode selectedTreeNode;

    @Getter
    final Filters filters;

    @PostConstruct
    public void init() {
        update();
    }

    public void update() {
        this.mtrsTreeNode = mtrTreeBuilder.buildTreeNode(filters.toSearchCriteria());
    }

    public Object getSelectedEntity() {
        Optional<MaterialTechnicalResourceNodeDto> mtrNodeOptional = getSelectedMtrNode();

        if (mtrNodeOptional.isEmpty()) {
            return null;
        }

        UUID id = mtrNodeOptional.get().getId();

        return isSelectedProductClass()
                ? mtrClassService.get(id)
                : mtrService.get(id);
    }

    public boolean isSelectedProductClass() {
        return getSelectedMtrNode()
                .map(MaterialTechnicalResourceNodeDto::isProductClass)
                .orElse(true);
    }

    private Optional<MaterialTechnicalResourceNodeDto> getSelectedMtrNode() {
        return Optional.ofNullable(selectedTreeNode)
                .map(TreeNode::getData)
                .map(MaterialTechnicalResourceNodeDto.class::cast);
    }

    public String getEditorTitile() {
        return isSelectedProductClass()
                ? "editMtrClass"
                : "editMtr";
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String nameTemplate;
        String fullKsssCode;
        boolean onlySelectable = true;

        public MaterialTechnicalResourceNodeSearchCriteria toSearchCriteria() {
            return MaterialTechnicalResourceNodeSearchCriteria.builder()
                    .nameTemplate(strip(nameTemplate))
                    .code(strip(fullKsssCode))
                    .documentType(DICTIONARY)
                    .onlySelectable(onlySelectable)
                    .build();
        }
    }
}
