package com.icicall.lukoil.superproject.web.components.materialtechnicalresources;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.web.dictionaries.materialtechnicalresources.MaterialTechnicalResourceTreeBuilder;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.primefaces.model.TreeNode;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component("mtrTreeSingleChooserManager")
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaterialTechnicalResourceNodeTreeSingleChooserManager {
    private static final String EMPTY = "";

    final ResourceBundle applicationBundle;
    final MaterialTechnicalResourceTreeBuilder treeBuilder;
    final User currentUser;
    final LocaleController localeController;

    public TreeNode search(@NonNull Filters filters) {
        return treeBuilder.buildTreeNode(buildNodeSearchCriteria(filters));
    }

    private MaterialTechnicalResourceNodeSearchCriteria buildNodeSearchCriteria(@NonNull Filters filters) {
        return MaterialTechnicalResourceNodeSearchCriteria.builder()
                .username(currentUser.getUsername())
                .nameTemplate(filters.getNameTemplate())
                .code(filters.getCode())
                .filterEmptyNodes(true)
                .cargoType(filters.getCargoType())
                .onlySelectable(true)
                .needToRestriction(filters.needToRestriction)
                .build();
    }

    public String getFormatValue(MaterialTechnicalResourceNodeDto node) {
        if (node == null) {
            return EMPTY;
        }

        String name = node.getLocalizedName(localeController.getLocale());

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
        CargoType cargoType;
        boolean needToRestriction;
    }
}
