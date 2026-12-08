package com.condation.elements.injector;

/*-
 * #%L
 * Elements Injector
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



import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultInjectorTest {

    @Test
    void duplicateBindingInSameInjectorFailsDuringModuleRegistration() {
        var exception = assertThrows(IllegalStateException.class, () -> DefaultInjector.create(
                bindings -> bindings.register(String.class, _ -> "first"),
                bindings -> bindings.register(String.class, _ -> "second")
        ));

        assertTrue(exception.getMessage().contains(String.class.getName()));
    }

    @Test
    void namedBindingsAreDistinctByNameAndTypeAndCannotBeOverwritten() {
        var injector = DefaultInjector.create(bindings -> {
            bindings.register("one", String.class, _ -> "first");
            bindings.register("two", String.class, _ -> "second");
            bindings.register("one", Integer.class, _ -> 42);
        });

        var exception = assertThrows(IllegalStateException.class,
                () -> injector.register("one", String.class, _ -> "replacement"));

        assertTrue(exception.getMessage().contains("one"));
        assertEquals("first", injector.getInstance("one", String.class));
        assertEquals("second", injector.getInstance("two", String.class));
        assertEquals(42, injector.getInstance("one", Integer.class));
    }

    @Test
    void parentSingletonUsesParentDependenciesWhenResolvedThroughChild() {
        var parent = DefaultInjector.create(bindings -> {
            bindings.register(String.class, _ -> "parent").singleton();
            bindings.register(Service.class, i -> new Service(i.getInstance(String.class))).singleton();
        });
        var child = DefaultInjector.create(parent,
                bindings -> bindings.register(String.class, _ -> "child").singleton());

        assertSame(parent.getInstance(Service.class), child.getInstance(Service.class));
        assertEquals("parent", child.getInstance(Service.class).value());
        assertEquals("child", child.getInstance(String.class));
    }

    private record Service(String value) {
    }
}
