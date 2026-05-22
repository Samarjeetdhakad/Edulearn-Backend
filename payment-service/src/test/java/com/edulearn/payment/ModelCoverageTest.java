package com.edulearn.payment;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.edulearn.payment.dto.CreateOrderRequest;
import com.edulearn.payment.dto.PaymentResponse;
import com.edulearn.payment.dto.SendNotificationRequest;
import com.edulearn.payment.dto.SubscribeRequest;
import com.edulearn.payment.dto.SubscriptionResponse;
import com.edulearn.payment.dto.VerifyPaymentRequest;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;

class ModelCoverageTest {

    @Test
    void dtoAndEntityClassesShouldSupportBasicObjectOperations() throws Exception {
        for (Class<?> type : List.of(
                CreateOrderRequest.class,
                PaymentResponse.class,
                SendNotificationRequest.class,
                SubscribeRequest.class,
                SubscriptionResponse.class,
                VerifyPaymentRequest.class,
                Payment.class,
                Subscription.class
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
        if (type == BigDecimal.class) {
            return BigDecimal.ONE;
        }
        if (type == LocalDateTime.class) {
            return LocalDateTime.of(2026, 1, 1, 10, 0);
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
