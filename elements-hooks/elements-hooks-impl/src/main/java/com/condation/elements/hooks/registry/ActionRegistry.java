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



import com.condation.elements.hooks.api.ActionFunction;
import com.condation.elements.hooks.ActionHook;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import java.util.Comparator;
import java.util.List;

/**
 * Stores and provides sorted access to registered action hooks.
 *
 * @author t.marx
 */
public class ActionRegistry {

    private final Multimap<String, ActionHook<?>> hooks = ArrayListMultimap.create();
    
    public <T> void register(String name, ActionFunction<T> function, int priority) {
        hooks.put(name, new ActionHook<>(name, priority, function));
    }

    public List<ActionHook<?>> get(String name) {
        return hooks.get(name).stream()
                .sorted(Comparator.comparingInt(ActionHook::priority))
                .toList();
    }

    public void putAll(ActionRegistry source) {
        hooks.putAll(source.hooks);
    }
}
