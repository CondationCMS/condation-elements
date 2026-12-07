package com.condation.elements.annotations;

/*-
 * #%L
 * Elements Annotations
 * %%
 * Copyright (C) 2026 CondationElements
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */


import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * @author thmar
 */
@Slf4j
public class AnnotationsUtil {

	public static <A extends Annotation, R> List<CMSAnnotation<A, R>> process(Object target, Class<A> annotation, Class<R> returnType) {
		return process(target, annotation, Collections.emptyList(), returnType);
	}

	public static <A extends Annotation, R> List<CMSAnnotation<A, R>> process(Object target, Class<A> annotationClass, List<Class<?>> parameters, Class<R> returnType) {
		Objects.requireNonNull(target);
		Objects.requireNonNull(annotationClass);
		Objects.requireNonNull(parameters);

		List<CMSAnnotation<A, R>> result = new ArrayList();
		Class<?> clazz = target.getClass();
		for (Method method : clazz.getMethods()) {
			if (!method.isAnnotationPresent(annotationClass)) {
				continue;
			}
			if (!hasValidSignatur(method, parameters, returnType)) {
				continue;
			}

			A annotation = method.getAnnotation(annotationClass);

			result.add(new CMSAnnotation<>(annotation, (params) -> {
				try {
					return (R) method.invoke(target, params);
				} catch (IllegalAccessException | InvocationTargetException ex) {
					log.error("", ex);
					throw new AnnotationExecutionException(ex.getMessage());
				}
			}));
		}

		return result;
	}

	private static boolean hasValidSignatur(Method method, List<Class<?>> parameters, Class<?> returnType) {

		if (!Modifier.isPublic(method.getModifiers())) {
			return false;
		}

		if (returnType != Void.class) {
			Class<?> actualReturnType = method.getReturnType();
			if (returnType == Object.class) {
				if (actualReturnType == Void.TYPE) {
					return false;
				}
			} else if (!actualReturnType.equals(returnType)) {
				return false;
			}
		}

		Class<?>[] params = method.getParameterTypes();

		if (params.length != parameters.size()) {
			return false;
		}

		for (int i = 0; i < params.length; i++) {
			if (!params[i].isAssignableFrom(parameters.get(i))) {
				return false;
			}
		}

		return true;
	}

	public record CMSAnnotation<A extends Annotation, R>(A annotation, Function<Object[], R> function) {

		public R invoke(Object... parameters) {
			return function.apply(parameters);
		}
	}
}
