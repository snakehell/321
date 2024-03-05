package com.icicall.lukoil.superproject.application.history;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import javax.persistence.DiscriminatorColumn;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AudClassFactory {

    private static final String DEFAULT_PACKAGE_PREFIX = "com.icicall.lukoil.superproject.domain.main";

    static Set<Class<?>> produceClasses() {

        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Audited.class));

        return scanner
                .findCandidateComponents(DEFAULT_PACKAGE_PREFIX)
                .stream()
                .map(beanDefinition -> {
                    try {
                        return Class.forName(beanDefinition.getBeanClassName());
                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException("Not found audited class with name "
                                + beanDefinition.getBeanClassName());
                    }
                })
                .filter(clazz -> notInJpaInheritanceHierarchy(clazz)
                        && isNotHiddenAudClass(clazz)
                        && existsRequiredMetadata(clazz))
                .collect(Collectors.toSet());
    }

    private static boolean notInJpaInheritanceHierarchy(Class<?> clazz) {
        return clazz.getSuperclass().getAnnotation(Entity.class) == null
                && clazz.getAnnotation(Inheritance.class) == null
                && clazz.getAnnotation(DiscriminatorColumn.class) == null;
    }

    private static boolean isNotHiddenAudClass(Class<?> entityClass) {
        AudClass audClass = entityClass.getAnnotation(AudClass.class);
        return audClass == null || !audClass.hidden();
    }

    private static boolean existsRequiredMetadata(Class<?> entityClass) {
        return Arrays.stream(entityClass.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Id.class))
                .count() == 1;
    }
}
