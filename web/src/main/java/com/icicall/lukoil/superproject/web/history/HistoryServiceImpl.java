package com.icicall.lukoil.superproject.web.history;

import com.icicall.ideal.portal.spring.core.history.HistoryService;
import com.icicall.ideal.portal.spring.web.history.ClassDto;
import com.icicall.ideal.portal.spring.web.history.HistoryDto;
import com.icicall.ideal.portal.spring.web.history.HistorySearchCriteria;
import com.icicall.ideal.portal.spring.web.history.ObjectFieldDiffDto;
import com.icicall.ideal.portal.spring.web.history.ObjectFieldValueDto;
import com.icicall.ideal.portal.spring.web.user.AccessLevels;
import com.icicall.lukoil.superproject.application.history.AudService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HistoryServiceImpl implements HistoryService {

    AudService audService;
    AccessLevels accessLevels;

    @Override
    public Set<ClassDto> getAuditedClasses() {
        return audService.getAuditedClasses(accessLevels.canWrite())
                .stream()
                .map(HistoryConverter::convert)
                .collect(Collectors.toSet());
    }

    @Override
    public List<HistoryDto> getHistories(HistorySearchCriteria searchCriteria) {
        return audService.getHistories(HistoryConverter.convert(searchCriteria))
                .stream()
                .map(HistoryConverter::convert)
                .collect(Collectors.toList());
    }

    @Override
    public List<ObjectFieldValueDto> getCurrentObjectState(ClassDto classDto, Object id) {
        return audService.getCurrentObjectState(HistoryConverter.convert(classDto), id).stream()
                .map(HistoryConverter::convert)
                .collect(Collectors.toList());
    }

    @Override
    public List<ObjectFieldDiffDto> getObjectDiff(ClassDto classDto, Object id, int i) {
        return audService.getObjectDiff(HistoryConverter.convert(classDto), id, i).stream()
                .map(HistoryConverter::convert)
                .collect(Collectors.toList());
    }
}
