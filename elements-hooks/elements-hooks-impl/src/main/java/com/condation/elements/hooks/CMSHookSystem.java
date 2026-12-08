package com.condation.elements.hooks;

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



import com.condation.elements.hooks.api.annotations.Scope;
import com.condation.elements.hooks.api.ActionFunction;
import com.condation.elements.hooks.api.FilterFunction;
import com.condation.elements.hooks.api.HookSystem;
import java.util.List;
import com.condation.elements.hooks.annotation.AnnotationHookRegistrar;
import com.condation.elements.hooks.executor.ActionExecutor;
import com.condation.elements.hooks.executor.FilterExecutor;
import com.condation.elements.hooks.registry.ActionRegistry;
import com.condation.elements.hooks.registry.FilterRegistry;
import java.util.Map;

/**
 * Default {@link HookSystem} implementation. Delegates to dedicated registries
 * and executors; annotation scanning is handled by {@link AnnotationHookRegistrar}.
 *
 * @author t.marx
 */
public class CMSHookSystem implements HookSystem {

    private final ActionRegistry actionRegistry;
    private final FilterRegistry filterRegistry;
    private final ActionExecutor actionExecutor;
    private final FilterExecutor filterExecutor;
    private final AnnotationHookRegistrar annotationRegistrar;
    
    private Scope scope = null; 

    public CMSHookSystem (Scope scope) {
        this.scope = scope;
        this.actionRegistry = new ActionRegistry();
        this.filterRegistry = new FilterRegistry();
        this.actionExecutor = new ActionExecutor(actionRegistry);
        this.filterExecutor = new FilterExecutor(filterRegistry);
        this.annotationRegistrar = new AnnotationHookRegistrar(actionRegistry, filterRegistry, scope);
    }
    
    public CMSHookSystem() {
        this(Scope.APPLICATION);
    }

    public CMSHookSystem(CMSHookSystem source) {
        this(Scope.REQUEST);
        this.actionRegistry.putAll(source.actionRegistry);
        this.filterRegistry.putAll(source.filterRegistry);
    }

    @Override
    public void register(Object sourceObject) {
        annotationRegistrar.register(sourceObject);
    }

    @Override
    public <T> void registerAction(String name, ActionFunction<T> function) {
        registerAction(name, function, 10);
    }

    @Override
    public <T> void registerAction(String name, ActionFunction<T> function, int priority) {
        actionRegistry.register(name, function, priority);
    }

    @Override
    public <T> void registerFilter(String name, FilterFunction<T> function) {
        registerFilter(name, function, 10);
    }

    @Override
    public <T> void registerFilter(String name, FilterFunction<T> function, int priority) {
        filterRegistry.register(name, function, priority);
    }

    @Override
    public <T> List<T> doAction(String name) {
        return doAction(name, Map.of());
    }

    @Override
    public <T> List<T> doAction(String name, Map<String, Object> arguments) {
        return actionExecutor.execute(name, arguments);
    }

    @Override
    public <T> T doFilter(String name, T value) {
        return filterExecutor.execute(name, value);
    }
}
