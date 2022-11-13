package com.icicall.lukoil.superproject.web.utils;

import lombok.extern.slf4j.Slf4j;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

// TODO: extract to IdealFaces project
@Slf4j
public class LifeCycleListener implements PhaseListener {
    private final ThreadLocal<Long> timer = new ThreadLocal<>();

    public PhaseId getPhaseId() {
        return PhaseId.ANY_PHASE;
    }

    public void beforePhase(PhaseEvent event) {
        log.trace("START PHASE " + event.getPhaseId());
        timer.set(System.currentTimeMillis());
    }

    public void afterPhase(PhaseEvent event) {
        Long end = System.currentTimeMillis();
        Long start = timer.get();
        timer.remove();

        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc.isValidationFailed()) {
            log.debug("Validate failed: ");
            for (FacesMessage fm : fc.getMessageList()) {
                log.debug(fm.getSummary());
            }
        }

        log.trace("END PHASE " + event.getPhaseId() + " : " + (end - start) + " ms ");
    }
}
