package com.icicall.lukoil.superproject.web.components;

import com.icicall.ideal.idealfaces.components.Chooser;
import com.icicall.ideal.idealfaces.components.IdealFacesInputComponent;
import com.icicall.ideal.idealfaces.util.ResourceBundleMap;
import org.omnifaces.util.Ajax;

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
import java.util.List;
import java.util.Map;

//TODO: refactor as Idealfaces Chooser
@FacesComponent(LinkChooser.NAME)
public class LinkChooser extends UIInput implements NamingContainer, IdealFacesInputComponent {
    static final String NAME = "com.icicall.lukoil.superproject.web.components.LinkChooser";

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
        return getSelectedItem() != null
                ? getSelectedItem().toString()
                : "";
    }

    @Override
    protected Object getConvertedValue(FacesContext context, Object newSubmittedValue) throws ConverterException {
        return getSelectedItem();
    }

    public void search() {
        List items = (List) getSearchAction().invoke(getFacesContext().getELContext(), null);
        setItems(items);
    }

    public void choose(Object item) {
        setSelectedItem(item);
        if (getOnChange() != null) {
            Ajax.oncomplete(getOnChange());
        }
        Ajax.oncomplete("$(document.getElementById('" + getClientId() + ":popup')).modal('close')");
    }

    public void beforePopupOpen() {
        if (isClearSearchResultBeforePopupOpen()) {
            setItems(null);
        }

        MethodExpression actionBeforePopupOpen = getActionBeforePopupOpen();

        if (actionBeforePopupOpen == null) {
            return;
        }

        actionBeforePopupOpen.invoke(getFacesContext().getELContext(), null);
    }

    public Object formatValue(Object value) {
        ELContext context = getFacesContext().getELContext();
        LambdaExpression valueFormatter = getValueFormatter();

        if (value == null) {
            return "";
        }

        if (valueFormatter == null) {
            return value.toString();
        }

        return valueFormatter.invoke(context, value);
    }

    private LambdaExpression getValueFormatter() {
        return (LambdaExpression) getAttributes().get("valueFormatter");
    }

    private MethodExpression getSearchAction() {
        return (MethodExpression) getAttributes().get("searchAction");
    }

    private String getOnChange() {
        return (String) getAttributes().get("onChange");
    }

    private MethodExpression getActionBeforePopupOpen() {
        return (MethodExpression) getAttributes().get("beforePopupOpen");
    }

    private boolean isClearSearchResultBeforePopupOpen() {
        return (boolean) getAttributes().get("clearSearchResultBeforePopupOpen");
    }

    public List getItems() {
        return (List) getStateHelper().get(Property.ITEMS);
    }

    private void setItems(List items) {
        getStateHelper().put(Property.ITEMS, items);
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

    @Override
    public Map<String, String> getResourceBundleMap() {
        return ResourceBundleMap.of(Chooser.class.getName());
    }

    @Override
    public void setValid(boolean valid) {
        super.setValid(valid);
    }

    private enum Property {
        ITEMS,
        SELECTED_ITEM
    }
}
