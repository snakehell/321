package com.icicall.lukoil.superproject.web.dictionaries.materialtechnicalresources;

import com.icicall.ideal.idealfaces.components.TreeBuilder;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.web.config.TreeIconsConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaterialTechnicalResourceTreeBuilder implements Serializable {
    final MaterialTechnicalResourceNodeService nodeService;

    public TreeNode buildTreeNode(MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        if (!StringUtils.hasText(searchCriteria.getNameTemplate()) && !StringUtils.hasText(searchCriteria.getCode())) {
            return buildTreeNode(searchCriteria, false);
        }

        return buildTreeNode(searchCriteria, true);
    }

    public TreeNode buildTreeNode(MaterialTechnicalResourceNodeSearchCriteria searchCriteria, boolean expanded) {
        Set<MaterialTechnicalResourceNodeDto> mtrNodes = getMtrNodes(searchCriteria);

        TreeBuilder.Config<MaterialTechnicalResourceNodeDto, UUID> config = buildConfig(mtrNodes);

        return expanded
                ? TreeBuilder.buildTypedAndExpandFiltered(config, mtrNodes::contains, DefaultTreeNode::new)
                : TreeBuilder.buildTyped(config, DefaultTreeNode::new);
    }

    private Set<MaterialTechnicalResourceNodeDto> getMtrNodes(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        return new HashSet<>(nodeService.getAll(searchCriteria));
    }

    private TreeBuilder.Config<MaterialTechnicalResourceNodeDto, UUID> buildConfig(
            Set<MaterialTechnicalResourceNodeDto> mtrNodes) {
        return TreeBuilder.Config.<MaterialTechnicalResourceNodeDto, UUID>builder()
                .data(mtrNodes)
                .toPrimaryKey(MaterialTechnicalResourceNodeDto::getId)
                .toParentPrimaryKey(MaterialTechnicalResourceNodeDto::getParentId)
                .toType(getToTypeFunction())
                .comparator(Comparator.comparing(MaterialTechnicalResourceNodeDto::getName))
                .selected(p -> false)
                .build();
    }

    private Function<MaterialTechnicalResourceNodeDto, String> getToTypeFunction() {
        return pn -> pn.isProductClass()
                ? TreeIconsConfig.FOLDER_TYPE
                : DefaultTreeNode.DEFAULT_TYPE;
    }
}
