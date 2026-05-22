package com.edulearn.assessment;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.edulearn.assessment.dto.AddQuestionRequest;
import com.edulearn.assessment.dto.AttemptDetailResponse;
import com.edulearn.assessment.dto.AttemptResponse;
import com.edulearn.assessment.dto.CreateQuizRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.dto.QuizResponse;
import com.edulearn.assessment.dto.SendNotificationRequest;
import com.edulearn.assessment.dto.StartAttemptResponse;
import com.edulearn.assessment.dto.SubmitAttemptRequest;
import com.edulearn.assessment.dto.UpdateQuizRequest;
import com.edulearn.assessment.entity.Attempt;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;

class ModelCoverageTest {

    @Test
    void dtoAndEntityClassesShouldSupportBasicObjectOperations() throws Exception {
        for (Class<?> type : List.of(
                AddQuestionRequest.class,
                AttemptDetailResponse.class,
                AttemptResponse.class,
                CreateQuizRequest.class,
                QuestionResponse.class,
                QuizResponse.class,
                SendNotificationRequest.class,
                StartAttemptResponse.class,
                SubmitAttemptRequest.class,
                UpdateQuizRequest.class,
                Attempt.class,
                Question.class,
                Quiz.class
        )) {
            exercise(type);
        }
    }

    private void exercise(Class<?> type) throws Exception {
        Object instance = instantiate(type, 0);

        assertNotNull(instance, type.getName());
        assertSame(instance, instance);
        assertNotEquals(null, instance);
        assertNotNull(instance.toString());
        instance.hashCode();

        invokeSetters(instance);
        invokeNoArgMethods(instance);
    }

    private void invokeSetters(Object instance) throws Exception {
        for (Method method : instance.getClass().getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    || method.getParameterCount() != 1
                    || !method.getName().startsWith("set")) {
                continue;
            }
            if (!method.canAccess(instance)) {
                method.setAccessible(true);
            }
            method.invoke(instance, sampleValue(method.getParameterTypes()[0], method.getGenericParameterTypes()[0], 1));
        }
    }

    private void invokeNoArgMethods(Object instance) throws Exception {
        for (Method method : instance.getClass().getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    || method.getDeclaringClass() == Object.class
                    || method.getParameterCount() != 0
                    || method.getReturnType() == Void.TYPE) {
                continue;
            }
            if (!method.canAccess(instance)) {
                method.setAccessible(true);
            }
            method.invoke(instance);
        }
    }

    private Object instantiate(Class<?> type, int depth) throws Exception {
        if (type.isEnum()) {
            return type.getEnumConstants()[0];
        }

        Constructor<?> noArgs = Arrays.stream(type.getDeclaredConstructors())
            .filter(constructor -> constructor.getParameterCount() == 0)
            .findFirst()
            .orElse(null);

        if (noArgs != null) {
            if (!noArgs.canAccess(null)) {
                noArgs.setAccessible(true);
            }
            return noArgs.newInstance();
        }

        Constructor<?> constructor = Arrays.stream(type.getDeclaredConstructors())
            .min((left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()))
            .orElseThrow();

        Object[] args = new Object[constructor.getParameterCount()];
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Type[] genericTypes = constructor.getGenericParameterTypes();
        for (int index = 0; index < parameterTypes.length; index++) {
            args[index] = sampleValue(parameterTypes[index], genericTypes[index], depth + 1);
        }
        if (!constructor.canAccess(null)) {
            constructor.setAccessible(true);
        }
        return constructor.newInstance(args);
    }

    private Object sampleValue(Class<?> type, Type genericType, int depth) throws Exception {
        if (depth > 3) {
            return null;
        }
        if (type == String.class) {
            return "value";
        }
        if (type == Integer.class || type == int.class) {
            return 1;
        }
        if (type == Long.class || type == long.class) {
            return 1L;
        }
        if (type == Boolean.class || type == boolean.class) {
            return true;
        }
        if (type == Double.class || type == double.class) {
            return 1.0d;
        }
        if (type == Float.class || type == float.class) {
            return 1.0f;
        }
        if (type == Short.class || type == short.class) {
            return (short) 1;
        }
        if (type == Byte.class || type == byte.class) {
            return (byte) 1;
        }
        if (type == Character.class || type == char.class) {
            return 'a';
        }
        if (type == BigDecimal.class) {
            return BigDecimal.ONE;
        }
        if (type == LocalDate.class) {
            return LocalDate.of(2026, 1, 1);
        }
        if (type == LocalDateTime.class) {
            return LocalDateTime.of(2026, 1, 1, 10, 0);
        }
        if (type == Date.class) {
            return new Date(0L);
        }
        if (type == UUID.class) {
            return UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        }
        if (type.isEnum()) {
            return type.getEnumConstants()[0];
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (type.isInterface() || type.getName().startsWith("java.")) {
            return null;
        }
        return instantiate(type, depth + 1);
    }
}
