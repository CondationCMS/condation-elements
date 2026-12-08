package com.condation.elements.hooks.annotation;

/*-
 * #%L
 * Elements HookSystem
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




import com.condation.elements.hooks.api.annotations.Action;
import com.condation.elements.hooks.api.annotations.Filter;
import com.condation.elements.hooks.api.ActionFunction;
import com.condation.elements.hooks.api.ActionContext;
import com.condation.elements.hooks.api.FilterContext;
import com.condation.elements.hooks.api.FilterFunction;
import com.condation.elements.annotations.ParamAnnotationUtil;
import com.condation.elements.hooks.api.annotations.Scope;
import com.condation.elements.hooks.registry.ActionRegistry;
import com.condation.elements.hooks.registry.FilterRegistry;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Scans an object for {@link Action} and {@link Filter} annotated methods and
 * registers them in the corresponding registries.
 * <p>
 * Two method styles are supported for each hook type:
 * <ul>
 *   <li><b>Context style</b> – single {@code ActionContext} / {@code FilterContext} parameter (original API)</li>
 *   <li><b>Named-params style</b> (actions) – every parameter carries
 *     {@link com.condation.elements.annotations.Param Param}; values are resolved
 *       by name from the hook's argument map at invocation time</li>
 *   <li><b>Direct-value style</b> (filters) – single non-{@code FilterContext} parameter; receives the
 *       current filter value directly</li>
 * </ul>
 *
 * @author t.marx
 */
@Slf4j
@RequiredArgsConstructor
public class AnnotationHookRegistrar {

    private final ActionRegistry actionRegistry;
    private final FilterRegistry filterRegistry;
    private final Scope scope;

    public void register(Object source) {
        for (Method method : source.getClass().getMethods()) {
            if (!Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            if (method.isAnnotationPresent(Action.class)) {
                registerAction(source, method);
            }
            if (method.isAnnotationPresent(Filter.class)) {
                registerFilter(source, method);
            }
        }
    }

    private void registerAction(Object target, Method method) {
        Action annotation = method.getAnnotation(Action.class);
        
        if (!scope.equals(annotation.scope())) {
            return;
        }
        
        ActionFunction<?> fn = buildActionFunction(target, method);
        if (fn != null) {
            actionRegistry.register(annotation.value(), fn, annotation.priority());
        }
    }

    private void registerFilter(Object target, Method method) {
        Filter annotation = method.getAnnotation(Filter.class);
        
        if (!scope.equals(annotation.scope())) {
            return;
        }
        
        FilterFunction<?> fn = buildFilterFunction(target, method);
        if (fn != null) {
            filterRegistry.register(annotation.value(), fn, annotation.priority());
        }
    }

    private ActionFunction<?> buildActionFunction(Object target, Method method) {
        Parameter[] params = method.getParameters();

        if (ParamAnnotationUtil.isContextStyle(params, ActionContext.class)) {
            return context -> ParamAnnotationUtil.invokeOrNull(target, method, context);
        }

        String[] names = ParamAnnotationUtil.extractParamNames(params);
        if (names != null) {
            return context -> ParamAnnotationUtil.invokeOrNull(target, method,
                    ParamAnnotationUtil.resolveArgs(context.arguments(), names));
        }

        log.warn("@Action method '{}' in '{}' has unsupported signature — skipped",
                method.getName(), target.getClass().getSimpleName());
        return null;
    }

    private FilterFunction<?> buildFilterFunction(Object target, Method method) {
        Parameter[] params = method.getParameters();

        if (ParamAnnotationUtil.isContextStyle(params, FilterContext.class)) {
            return context -> ParamAnnotationUtil.invokeOrNull(target, method, context);
        }

        if (params.length == 1) {
            return context -> ParamAnnotationUtil.invokeOrNull(target, method, context.value());
        }

        log.warn("@Filter method '{}' in '{}' has unsupported signature — skipped",
                method.getName(), target.getClass().getSimpleName());
        return null;
    }
}
