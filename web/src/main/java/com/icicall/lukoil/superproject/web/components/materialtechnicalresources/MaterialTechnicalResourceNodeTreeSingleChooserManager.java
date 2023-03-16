package com.icicall.lukoil.superproject.web.components.materialtechnicalresources;

import com.icicall.ideal.idealfaces.components.TreeBuilder;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.web.config.TreeIconsConfig;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@Component("mtrTreeSingleChooserManager")
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaterialTechnicalResourceNodeTreeSingleChooserManager {
    private static final String EMPTY = "";

    final ResourceBundle applicationBundle;
    final MaterialTechnicalResourceNodeService service;
    final User currentUser;

    public TreeNode search(@NonNull Filters filters) {
        MaterialTechnicalResourceNodeSearchCriteria searchCriteria =
                MaterialTechnicalResourceNodeSearchCriteria.builder()
                        .username(currentUser.getUsername())
                        .nameTemplate(filters.getNameTemplate())
                        .code(filters.getCode())
                        .build();

        Set<MaterialTechnicalResourceNodeDto> productNodes = getProductNodes(searchCriteria);

        TreeBuilder.Config<MaterialTechnicalResourceNodeDto, UUID> buildConfig =
                TreeBuilder.Config.<MaterialTechnicalResourceNodeDto, UUID>builder()
                        .data(productNodes)
                        .toPrimaryKey(MaterialTechnicalResourceNodeDto::getId)
                        .toParentPrimaryKey(MaterialTechnicalResourceNodeDto::getParentId)
                        .toType(convertToType())
                        .comparator(Comparator.comparing(MaterialTechnicalResourceNodeDto::getName))
                        .selected(p -> false)
                        .build();

        TreeNode treeNode = TreeBuilder.buildTyped(buildConfig, DefaultTreeNode::new);

        if (!StringUtils.hasText(filters.getNameTemplate()) && !StringUtils.hasText(filters.getCode())) {
            return treeNode;
        }

        return TreeBuilder.buildTypedAndExpandFiltered(buildConfig, productNodes::contains, DefaultTreeNode::new);
    }

    protected Function<MaterialTechnicalResourceNodeDto, String> convertToType() {
        return pn -> pn.isProductClass()
                ? TreeIconsConfig.FOLDER_TYPE
                : DefaultTreeNode.DEFAULT_TYPE;
    }

    private Set<MaterialTechnicalResourceNodeDto> getProductNodes(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {

        List<MaterialTechnicalResourceNodeDto> productNodes = service.getAllWithoutEmptyClasses(searchCriteria);
        return new HashSet<>(productNodes);
    }

    public String getFormatValue(MaterialTechnicalResourceNodeDto node) {
        if (node == null) {
            return EMPTY;
        }

        String name = node.getName();

        if (node.isProductClass()) {
            return name;
        }

        String ksssCodeLabel = applicationBundle.getString("ksssCode");
        String ksssCode = node.getCode();

        return String.format("%s (%s: %s)", name, ksssCodeLabel, ksssCode);
    }

    @Value
    @Builder
    public static class Filters {
        String nameTemplate;
        String code;
    }
}
