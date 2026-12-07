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
import com.condation.elements.injector.api.Module;
import com.condation.elements.injector.api.Injector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 *
 * @author thorstenmarx
 */
public class DefaultInjector implements Injector {
	
	private static final String DEFAULT_NAME = "#name#";
	
	private final ConcurrentMap<BindingKey, DefaultBinding<?>> bindings = new ConcurrentHashMap<>();
	
	private Injector parent;
	
	private DefaultInjector (Injector parent) {
		this.parent = parent;
	}
	
	public static Injector create (Module... modules) {
		return create(null, modules);
	}
	
	public static Injector create (Injector parent, Module... modules) {
		var injector = new DefaultInjector(parent);
		
		
		if (modules != null) {
			Stream.of(modules).forEach(module -> module.register(injector));
		}
		
		return injector;
	}

	@Override
	public <T> Binding register(Class<T> clazz, Function<Injector, T> newInstanceFunction) {
		return register(DEFAULT_NAME, clazz, newInstanceFunction);
	}

	@Override
	public <T> T getInstance(Class<T> clazz) {
		return getInstance(DEFAULT_NAME, clazz);
	}

	@Override
	public <T> Binding register(String name, Class<T> clazz, Function<Injector, T> newInstanceFunction) {
		var binding = new DefaultBinding<T>();
		
		binding.function = newInstanceFunction;
		
		final BindingKey bindingKey = new BindingKey(name, clazz);

		if (bindings.putIfAbsent(bindingKey, binding) != null) {
			throw new IllegalStateException(
					"Binding already registered: " + clazz.getName() + " (name: " + name + ")"
			);
		}
		
		return binding;
	}

	@Override
	public <T> T getInstance(String name, Class<T> clazz) {
		DefaultBinding<T> binding = (DefaultBinding<T>) bindings.get(new BindingKey(name, clazz));
		
		if (binding != null) {
			return binding.newInstance(this);
		} 
		
		if (parent != null) {
			return parent.getInstance(name, clazz);
		}
		
		throw new IllegalStateException("No binding for " + clazz.getName() + " with name '" + name + "'");
	}

	@Override
	public void initializeEager() {
		bindings.values().stream()
				.filter(binding -> binding.eager)
				.forEach(binding -> binding.newInstance(this));
	}
	
	private record BindingKey (String name, Class<?> clazz) {}
}
