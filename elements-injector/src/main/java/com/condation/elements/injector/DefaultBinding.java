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


import com.condation.elements.injector.api.Binding;
import com.condation.elements.injector.api.Injector;
import java.util.Objects;
import java.util.function.Function;

/**
 *
 * @author thorstenmarx
 */
public class DefaultBinding<T> implements Binding {

    Function<Injector, T> function;

    boolean singleton = false;

    boolean eager = false;

    private volatile T singletonInstance;

    T newInstance(Injector injector) {
        if (!singleton) {
            return function.apply(injector);
        }

        T instance = singletonInstance;
        if (instance == null) {
            synchronized (this) {
                instance = singletonInstance;
                if (instance == null) {
                    instance = Objects.requireNonNull(
                            function.apply(injector),
                            "Singleton factory returned null"
                    );
                    singletonInstance = instance;
                }
            }
        }

        return instance;
    }

    @Override
    public void singleton() {
        this.singleton = true;
    }

    @Override
    public void eager() {
        this.singleton = true;
        this.eager = true;
    }

}
