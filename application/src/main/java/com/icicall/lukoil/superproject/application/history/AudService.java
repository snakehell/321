package com.icicall.lukoil.superproject.application.history;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.persistence.EntityManager;
import javax.persistence.Id;
import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.application.history.HistoryUtils.getIdFields;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AudService {

    private static final Set<Class<?>> AUDITED_CLASSES;
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    EntityManager entityManager;

    static {
        AUDITED_CLASSES = Collections.unmodifiableSet(AudClassFactory.produceClasses());
    }

    public Set<AudClassDto> getAuditedClasses(boolean includeTechnical) {
        return AUDITED_CLASSES.stream()
                .filter(clazz -> includeTechnical || !isTechnical(clazz))
                .map(AudClassDto::of)
                .collect(Collectors.toUnmodifiableSet());
    }

    private boolean isTechnical(Class<?> clazz) {
        AudClass audClass = clazz.getAnnotation(AudClass.class);
        return audClass != null && audClass.technical();
    }

    public List<AudDto> getHistories(AudSearchCriteria searchCriteria) {
        if (searchCriteria.getObjectsWithIds().isEmpty()) {
            return Collections.emptyList();
        }

        AuditReader reader = AuditReaderFactory.get(entityManager);

        return searchCriteria.getObjectsWithIds().stream()
                .map(className -> getAuds(className, searchCriteria, reader))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private List<AudDto> getAuds(ObjectPropertyDto object, AudSearchCriteria searchCriteria, AuditReader reader) {
        Class<?> clazz = buildClass(object.getClassName());
        AuditQuery auditQuery = reader.createQuery().forRevisionsOfEntity(clazz, false, true);

        List<String> ids = searchCriteria.getIds();
        if (!ids.isEmpty()) {
            Object id = convertStringToTypedObject(object.getId(), clazz);
            auditQuery.add(AuditEntity.id().eq(id));
        }

        if (!ObjectUtils.isEmpty(searchCriteria.getUsername())) {
            String usernameTemplate = "%" + searchCriteria.getUsername() + "%";
            auditQuery.add(AuditEntity.revisionProperty("username").ilike(usernameTemplate));
        }

        if (!ObjectUtils.isEmpty(searchCriteria.getRevisionType())) {
            auditQuery.add(AuditEntity.revisionType().eq(searchCriteria.getRevisionType()));
        }

        auditQuery
                .add(AuditEntity.revisionProperty("timestamp")
                        .ge(timeToLong(searchCriteria.getDateFrom().atStartOfDay())))
                .add(AuditEntity.revisionProperty("timestamp")
                        .le(timeToLong(searchCriteria.getDateTo()
                                .plusDays(1)
                                .atStartOfDay()
                                .minusNanos(1))));

        auditQuery.addOrder(AuditEntity.revisionNumber().desc())
                .addProjection(AuditEntity.id())
                .addProjection(AuditEntity.revisionNumber())
                .addProjection(AuditEntity.revisionProperty("timestamp"))
                .addProjection(AuditEntity.revisionProperty("username"))
                .addProjection(AuditEntity.revisionType())
                .addProjection(AuditEntity.selectEntity(false));

        @SuppressWarnings("unchecked")
        List<Object[]> rawHistories = auditQuery.getResultList();

        return rawHistories.stream()
                .filter(rawHistory -> isContainValue(rawHistory, searchCriteria.getValue()))
                .map(rawHistory -> buildAudDto(rawHistory, AudClassDto.of(clazz)))
                .collect(Collectors.toList());
    }

    public List<FieldValueDto> getCurrentObjectState(AudClassDto audClassDto, Object objectId) {

        Class<?> clazz = buildClass(audClassDto.getCanonicalName());

        AuditReader reader = AuditReaderFactory.get(entityManager);
        AuditQuery auditQuery = reader.createQuery().forRevisionsOfEntity(clazz, false);

        auditQuery
                .add(AuditEntity.id().eq(objectId))
                .add(AuditEntity.revisionNumber().maximize().add(AuditEntity.id().eq(objectId)))
                .addProjection(AuditEntity.selectEntity(false));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> foundEntityList = auditQuery.getResultList();

        if (foundEntityList.isEmpty()) {
            return Collections.emptyList();
        }

        if (foundEntityList.size() > 1) {
            throw new RuntimeException("Found more than one latest revision for entity with id " + objectId);
        }

        Map<String, Object> foundEntity = foundEntityList.get(0);

        return foundEntity.entrySet()
                .stream()
                .filter(entry -> !entry.getKey().equals("REVTYPE")
                        && !entry.getKey().equals("$type$"))
                .map(entry -> buildFieldValueDto(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(FieldValueDto::getField))
                .collect(Collectors.toList());
    }

    public List<FieldDiffDto> getObjectDiff(AudClassDto audClassDto, Object objectId, int revisionNumber) {
        Class<?> clazz = buildClass(audClassDto.getCanonicalName());

        AuditReader reader = AuditReaderFactory.get(entityManager);

        AuditQuery auditQuery = reader.createQuery().forRevisionsOfEntity(clazz, true);

        auditQuery.add(AuditEntity.id().eq(objectId))
                .add(AuditEntity.revisionNumber().le(revisionNumber))
                .addOrder(AuditEntity.revisionNumber().desc())
                .setMaxResults(2)
                .addProjection(AuditEntity.selectEntity(false));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rawResult = auditQuery.getResultList();

        Map<String, Object> currentRevision = rawResult.get(0);

        Map<String, Object> previousRevision = rawResult.size() != 1
                ? rawResult.get(1)
                : Collections.emptyMap();

        return currentRevision.entrySet()
                .stream()
                .filter(entry -> !entry.getKey().equals("REVTYPE")
                        && !entry.getKey().equals("$type$"))
                .map(entry -> buildFieldDiffDto(entry.getKey(),
                        entry.getValue(),
                        previousRevision.getOrDefault(entry.getKey(), null)))
                .sorted(Comparator.comparing(FieldDiffDto::getField))
                .collect(Collectors.toList());
    }

    private boolean isContainValue(Object[] rawHistory, String filterValue) {

        if (!ObjectUtils.isEmpty(filterValue)) {
            @SuppressWarnings("unchecked")
            HashMap<String, String> objectValues = (HashMap<String, String>) rawHistory[5];
            return objectValues.entrySet()
                    .stream()
                    .filter(this::isValidValues)
                    .anyMatch(entry -> String.valueOf(entry.getValue()).toLowerCase()
                            .contains(filterValue.toLowerCase()));
        }

        return true;
    }

    private Object convertStringToTypedObject(String id, Class<?> clazz) {
        AudClassDto.IdType idType = getIdFields(clazz).stream()
                .findAny()
                .map(Field::getType)
                .map(AudClassDto.IdType::getByType)
                .orElseThrow();

        return switch (idType) {
            case UUID -> UUID.fromString(id);
            case INTEGER -> Integer.valueOf(id);
            case LONG -> Long.valueOf(id);
            case STRING -> id;
            default -> throw new RuntimeException("Unsupported Id type");
        };
    }

    private boolean isValidValues(Map.Entry<String, String> entry) {
        return !entry.getKey().equals("REVTYPE")
                && !entry.getKey().equals("$type$")
                && !entry.getKey().contains("_id")
                && !entry.getKey().contains("originalId");
    }

    private Class<?> buildClass(String fullClassName) {
        try {
            return Class.forName(fullClassName);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Not found audited class with name " + fullClassName);
        }
    }

    private AudDto buildAudDto(Object[] rawHistory, AudClassDto audClassDto) {
        Object objectId = rawHistory[0];
        Integer revisionId = (Integer) rawHistory[1];
        Long timestampLong = (Long) rawHistory[2];
        LocalDateTime timestamp = longToTime(timestampLong);
        String username = (String) rawHistory[3];
        RevisionType revisionType = (RevisionType) rawHistory[4];
        @SuppressWarnings("unchecked")
        HashMap<String, String> objectValues = (HashMap<String, String>) rawHistory[5];

        List<String> values = objectValues.entrySet()
                .stream()
                .filter(this::isValidValues)
                .map(e -> String.valueOf(e.getValue()))
                .collect(Collectors.toList());

        return AudDto.builder()
                .date(timestamp)
                .revision(revisionId)
                .user(username)
                .revType(revisionType)
                .objectId(objectId)
                .auditedClass(audClassDto)
                .values(values)
                .build();
    }

    private FieldValueDto buildFieldValueDto(String fieldName, Object value) {
        if (fieldName.equals("originalId")) {
            return new FieldValueDto("id", getIdFromOriginalId(value));
        }
        if (value instanceof Instant) {
            return new FieldValueDto(fieldName, getFormattedDate(value));
        }
        return new FieldValueDto(fieldName, Objects.toString(value, null));
    }

    private FieldDiffDto buildFieldDiffDto(String fieldName, Object currentValue, Object previousValue) {
        if (fieldName.equals("originalId")) {
            return new FieldDiffDto("id",
                    getIdFromOriginalId(currentValue),
                    getIdFromOriginalId(previousValue));
        }
        if (currentValue instanceof Instant || previousValue instanceof Instant) {
            return new FieldDiffDto(fieldName,
                    getFormattedDate(currentValue),
                    getFormattedDate(previousValue));
        }

        return new FieldDiffDto(fieldName,
                Objects.toString(currentValue, null),
                Objects.toString(previousValue, null));
    }

    private String getFormattedDate(Object value) {
        if (value instanceof Instant) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT)
                    .withZone(ZoneId.systemDefault());
            return formatter.format((Instant) value);
        }
        return Objects.toString(value, null);
    }

    private String getIdFromOriginalId(Object rawOriginalId) {
        @SuppressWarnings("unchecked")
        Map<String, Object> originalId = (Map<String, Object>) rawOriginalId;
        Object id = Objects.requireNonNullElseGet(originalId, Collections::emptyMap)
                .getOrDefault("id", null);
        return Objects.toString(id, null);
    }

    public static Long timeToLong(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }

        Timestamp time = Timestamp.valueOf(dateTime);
        return time.getTime();
    }

    public static LocalDateTime longToTime(Long timestamp) {
        if (timestamp == null) {
            return null;
        }

        Timestamp time = new Timestamp(timestamp);
        return time.toLocalDateTime();
    }

    private AudClassDto.IdType getIdFieldType(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Id.class))
                .findAny()
                .map(id -> AudClassDto.IdType.valueOf(id.getType().getSimpleName().toUpperCase()))
                .orElseThrow(() -> new RuntimeException("Id field not found in class" + clazz.getSimpleName()));
    }
}
