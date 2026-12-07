package com.condation.elements.hooks.registry;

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



import com.condation.elements.hooks.api.FilterFunction;
import com.condation.elements.hooks.FilterHook;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;

/**
 * Stores and provides sorted access to registered filter hooks.
 *
 * @author t.marx
 */
@Slf4j
public class FilterRegistry {

    private final Multimap<String, FilterHook> hooks = ArrayListMultimap.create();

    public <T> void register(String name, FilterFunction<T> function, int priority) {
        hooks.put(name, new FilterHook<>(name, priority, function));
    }

    public List<FilterHook> get(String name) {
        return hooks.get(name).stream()
                .sorted(Comparator.comparingInt(FilterHook::priority))
                .toList();
    }


    public void putAll(FilterRegistry source) {
        hooks.putAll(source.hooks);
    }
}
