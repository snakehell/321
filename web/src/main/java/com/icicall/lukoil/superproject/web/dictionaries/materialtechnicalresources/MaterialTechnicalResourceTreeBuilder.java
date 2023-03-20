package com.icicall.lukoil.superproject.web.dictionaries.materialtechnicalresources;

import com.icicall.ideal.idealfaces.components.TreeBuilder;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.web.config.TreeIconsConfig;
import lombok.AllArgsConstructor;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@Component
@AllArgsConstructor
public class MaterialTechnicalResourceTreeBuilder implements Serializable {
    private final MaterialTechnicalResourceNodeService nodeService;

    public TreeNode buildTreeNode(MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        Set<MaterialTechnicalResourceNodeDto> productNodes =
                new HashSet<>(nodeService.getAll(searchCriteria));

        TreeBuilder.Config<MaterialTechnicalResourceNodeDto, UUID> config = buildConfig(productNodes);

        return TreeBuilder.buildTyped(config, DefaultTreeNode::new);
    }

    public TreeBuilder.Config<MaterialTechnicalResourceNodeDto, UUID> buildConfig(
            Set<MaterialTechnicalResourceNodeDto> productNodes) {
        return TreeBuilder.Config.<MaterialTechnicalResourceNodeDto, UUID>builder()
                .data(productNodes)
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
