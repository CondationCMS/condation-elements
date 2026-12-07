package com.condation.elements.hooks.api;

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


import java.util.List;
import java.util.Map;

/**
 *
 * Request based hook system.
 *
 * @author t.marx
 */
public interface HookSystem {

	void register(Object sourceObject);

	public <T> void registerAction(final String name, final ActionFunction<T> hookFunction);

	public <T> void registerAction(final String name, final ActionFunction<T> hookFunction, int priority);

	public <T> void registerFilter(final String name, final FilterFunction<T> hookFunction);

	public <T> void registerFilter(final String name, final FilterFunction<T> hookFunction, int priority);

	public <T> List<T> doAction(final String name);

	public <T> List<T> doAction(final String name, final Map<String, Object> arguments);

	/**
	 * Calls all filters with the given value in priority order and returns the
	 * final transformed value. If no filter is registered, the original value
	 * is returned unchanged.
	 */
	public <T> T doFilter(final String name, final T value);
}
