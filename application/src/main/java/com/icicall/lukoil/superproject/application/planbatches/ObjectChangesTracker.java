package com.icicall.lukoil.superproject.application.planbatches;

public interface ObjectChangesTracker {

    default boolean isModified(ComparedObjectBuilder changesBuilder, ComparedObjectBuilder initialBuilder) {
        ComparedObject changes = changesBuilder.get();
        ComparedObject initial = initialBuilder.get();
        return !changes.equals(initial);
    }

    interface ComparedObjectBuilder {
        ComparedObject get();
    }

    interface ComparedObject {
    }
}
