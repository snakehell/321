package com.icicall.lukoil.superproject.web.components;

import com.icicall.ideal.idealfaces.components.IdealFacesInputComponent;
import com.icicall.ideal.idealfaces.components.TreeChooser;
import com.icicall.ideal.idealfaces.util.DefaultTreeNodeHelper;
import com.icicall.ideal.idealfaces.util.ResourceBundleMap;
import org.omnifaces.util.Ajax;
import org.primefaces.model.TreeNode;

import javax.el.ELContext;
import javax.el.LambdaExpression;
import javax.el.MethodExpression;
import javax.faces.component.FacesComponent;
import javax.faces.component.NamingContainer;
import javax.faces.component.UIInput;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.faces.convert.ConverterException;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@FacesComponent(TreeLinkChooser.TYPE)
public class TreeLinkChooser extends UIInput implements NamingContainer, IdealFacesInputComponent {
    static final String TYPE = "com.icicall.lukoil.superproject.web.components.TreeLinkChooser";

    @Override
    public String getFamily() {
        return UINamingContainer.COMPONENT_FAMILY;
    }

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        setSelectedItem(getValue());
        super.encodeBegin(context);
    }

    // NOTE: this override is required in order to return not null value
    // (otherwise JSF will skip the conversion/validation/modelupdate).
    @Override
    public Object getSubmittedValue() {
        return getSelectedItem() != null ? getSelectedItem().toString() : "";
    }

    @Override
    public Map<String, String> getResourceBundleMap() {
        return ResourceBundleMap.of(TreeChooser.class.getName());
    }

    @Override
    public void setValid(boolean valid) {
        super.setValid(valid);
    }

    @Override
    protected Object getConvertedValue(FacesContext context, Object newSubmittedValue) throws ConverterException {
        return getSelectedItem();
    }

    public void search() {
        TreeNode newRoot = (TreeNode) getSearchAction().invoke(getFacesContext().getELContext(), null);
        setRoot(newRoot);
        setExpanded(false);

        if (isSelectOnlyLeaf()) {
            DefaultTreeNodeHelper.setSelectableForNodesByPredicate(newRoot, TreeNode::isLeaf);
        }

        Set<String> disabledTypes = getDisabledTypes();

        if (!disabledTypes.isEmpty()) {
            Predicate<TreeNode> disabledNodesCondition = tn -> !disabledTypes.contains(tn.getType());
            DefaultTreeNodeHelper.setSelectableForNodesByPredicate(newRoot, disabledNodesCondition);
        }
    }

    public void choose() {
        TreeNode selectedNode = getSelectedNode();

        setSelectedItem(selectedNode.getData());
        Ajax.oncomplete(String
                .format("M.Modal.getInstance(document.getElementById('%s:popup')).close()", getClientId()));

        if (getOnChange() != null) {
            Ajax.oncomplete(getOnChange());
        }
    }

    public void beforePopupOpen() {
        if (isClearSearchResultBeforePopupOpen()) {
            setRoot(null);
        }

        MethodExpression actionBeforePopupOpen = getActionBeforePopupOpen();

        if (actionBeforePopupOpen == null) {
            return;
        }

        actionBeforePopupOpen.invoke(getFacesContext().getELContext(), null);
    }

    public void clear() {
        setSelectedItem(null);
        Optional.ofNullable(getRoot())
                .ifPresent(r -> DefaultTreeNodeHelper.getChildNodesStream(r).forEach(n -> n.setSelected(false)));
        setSelectedNode(null);

        if (getOnChange() != null) {
            Ajax.oncomplete(getOnChange());
        }
    }

    public Object formatValue(Object value) {
        if (value == null) {
            return "";
        }

        LambdaExpression valueFormatter = getValueFormatter();

        if (valueFormatter == null) {
            return value.toString();
        }

        ELContext context = getFacesContext().getELContext();
        return valueFormatter.invoke(context, value);
    }

    private LambdaExpression getValueFormatter() {
        return (LambdaExpression) getAttributes().get("valueFormatter");
    }


    public void changeExpandMode() {
        setExpanded(!isExpanded());
        Optional.ofNullable(getRoot())
                .ifPresent(r -> DefaultTreeNodeHelper.expandAll(r, isExpanded()));
    }

    private MethodExpression getSearchAction() {
        return (MethodExpression) getAttributes().get("searchAction");
    }

    private MethodExpression getActionBeforePopupOpen() {
        return (MethodExpression) getAttributes().get("beforePopupOpen");
    }

    private boolean isClearSearchResultBeforePopupOpen() {
        return (boolean) getAttributes().get("clearSearchResultBeforePopupOpen");
    }

    public TreeNode getSelectedNode() {
        return (TreeNode) getStateHelper().get(Property.SELECTED_NODE);
    }

    public void setSelectedNode(TreeNode selectedNode) {
        getStateHelper().put(Property.SELECTED_NODE, selectedNode);
    }

    public TreeNode getRoot() {
        return (TreeNode) getStateHelper().get(Property.ROOT);
    }

    public void setRoot(TreeNode root) {
        getStateHelper().put(Property.ROOT, root);
    }

    public boolean isExpanded() {
        Object expanded = getStateHelper().get(Property.EXPANDED);

        if (expanded == null) {
            return false;
        }

        return (boolean) expanded;
    }

    private void setExpanded(boolean expanded) {
        getStateHelper().put(Property.EXPANDED, expanded);
    }

    private Object getSelectedItem() {
        Map map = (Map) getStateHelper().get(Property.SELECTED_ITEM);
        if (map != null) {
            return map.get(getClientId());
        }
        return null;
    }

    private void setSelectedItem(Object value) {
        if (value == null) {
            getStateHelper().remove(Property.SELECTED_ITEM, getClientId());
        } else {
            getStateHelper().put(Property.SELECTED_ITEM, getClientId(), value);
        }
    }

    private String getOnChange() {
        return (String) getAttributes().get("onChange");
    }

    private boolean isSelectOnlyLeaf() {
        return (boolean) getAttributes().get("selectOnlyLeaf");
    }

    private Set<String> getDisabledTypes() {
        String disabledTypesRaw = (String) getAttributes().get("disabledTypes");

        if (disabledTypesRaw == null) {
            return new HashSet<>();
        }

        String delimiter = "\\s+";
        String[] disabledTypes = disabledTypesRaw.split(delimiter);

        return Stream.of(disabledTypes)
                .collect(Collectors.toSet());
    }

    private enum Property {
        ROOT,
        SELECTED_NODE,
        EXPANDED,
        SELECTED_ITEM
    }
}
