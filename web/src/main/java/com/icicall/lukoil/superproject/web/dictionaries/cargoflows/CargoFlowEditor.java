package com.icicall.lukoil.superproject.web.dictionaries.cargoflows;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.web.materialtechnicalresources.AvailablePlanningMaterialTechnicalResourcesNodes;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;

import static java.text.MessageFormat.format;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoFlowEditor implements EditorController<CargoFlowDto> {

    final CargoFlowService cargoFlowService;
    final AvailablePlanningMaterialTechnicalResourcesNodes availableMtrNodes;
    final ResourceBundle messagesBundle;

    @Getter
    CargoFlowDto cargoFlow;
    @Getter
    List<MaterialTechnicalResourceNodeDto> availableProducts = new ArrayList<>();

    @Override
    public void prepare(CargoFlowDto cargoFlowDto) {
        this.cargoFlow = cargoFlowDto;

        fillProducts();
    }

    @Override
    public void save() {
        cargoFlowService.save(cargoFlow);
    }

    private void fillProducts() {
        fillAvailableProducts();

        if (!CollectionUtils.isEmpty(cargoFlow.getProducts())
                && !new HashSet<>(availableProducts).containsAll(cargoFlow.getProducts())) {

            cargoFlow.getProducts()
                    .stream()
                    .filter(p -> !availableProducts.contains(p))
                    .forEach(p -> {
                        availableProducts.add(p);
                        ToastAssistant.showInfo(format(messagesBundle.getString("productDataWasChanged"), p.getName()));
                    });
        }
    }

    private void fillAvailableProducts() {
        availableProducts.clear();

        if (cargoFlow.getCargoType() != null) {
            availableProducts.addAll(availableMtrNodes.getValuesByCargoType(cargoFlow.getCargoType()));
        }
    }

    public void onCargoTypeChange() {
        updateProducts();
    }

    private void updateProducts() {
        cargoFlow.getProducts().clear();
        fillAvailableProducts();

        if (availableProducts.size() == 1) {
            cargoFlow.getProducts().add(availableProducts.get(0));
        }
    }

    public Validator<List<MaterialTechnicalResourceNodeDto>> getProductValidator() {
        return (context, component, products) -> {
            if (CollectionUtils.isEmpty(products)) {
                return;
            }

            if (!new HashSet<>(availableMtrNodes.getValuesByCargoType(cargoFlow.getCargoType()))
                    .containsAll(products)) {
                throw new ValidatorException(Messages.createError(messagesBundle.getString("outdatedValuesPresent")));
            }
        };
    }
}
