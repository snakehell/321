package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.idealfaces.components.TreeTypeIcons;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TreeIconsConfig {

    public static final String FOLDER_TYPE = "folder";

    @Bean
    public TreeTypeIcons productNodeTypeIcons() {
        TreeTypeIcons productNodeTypeIcons = new TreeTypeIcons();
        productNodeTypeIcons.addIconsForType(FOLDER_TYPE, "fa fa-folder", "fa fa-folder-open");
        productNodeTypeIcons.addDefaultIcon("fa fa-tint");

        return productNodeTypeIcons;
    }
}
