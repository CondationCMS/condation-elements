package com.condation.elements.hooks.executor;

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


import com.condation.elements.hooks.api.FilterContext;
import com.condation.elements.hooks.registry.FilterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Executes all filter hooks registered under a given name, passing the value
 * through each filter in priority order.
 *
 * @author t.marx
 */
@Slf4j
@RequiredArgsConstructor
public class FilterExecutor {

    private final FilterRegistry registry;

    @SuppressWarnings("unchecked")
    public <T> T execute(String name, T value) {
        T result = value;

        for (var hook : registry.get(name)) {
            try {
                var context = new FilterContext<>(result);
                result = (T) hook.function().apply(context);
            } catch (Exception e) {
                log.error("error executing filter hook '{}'", name, e);
            }
        }
        
        return result;
    }
}
