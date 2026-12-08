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




import com.condation.elements.annotations.Param;
import com.condation.elements.hooks.CMSHookSystem;
import com.condation.elements.hooks.api.annotations.Filter;
import com.condation.elements.hooks.api.annotations.Action;
import com.condation.elements.hooks.api.annotations.Scope;
import com.condation.elements.hooks.api.ActionContext;
import com.condation.elements.hooks.api.FilterContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author t.marx
 */
public class CMSHookSystemTest {

	private CMSHookSystem hookSystem;
    
    private CMSHookSystem globalSystem;

	@BeforeEach
	public void setup() {
		hookSystem = new CMSHookSystem(Scope.REQUEST);
        globalSystem = new CMSHookSystem(Scope.APPLICATION);
	}

	@Test
	public void test_single_result() {
		hookSystem.registerAction("test/test1", (context) -> true);
		Assertions.assertThat(hookSystem.doAction("test/test1")).hasSize(1).contains(true);
	}

	@Test
	public void test_multiple_result() {
		hookSystem.registerAction("test/test1", (context) -> "test1");
		hookSystem.registerAction("test/test1", (context) -> "test2");
		Assertions.assertThat(hookSystem.doAction("test/test1")).hasSize(2).contains("test1", "test2");
	}

	@Test
	public void test_multiple_result_with_priority() {
		hookSystem.registerAction("test/test1", (context) -> "test3", 300);
		hookSystem.registerAction("test/test1", (context) -> "test1", 100);
		hookSystem.registerAction("test/test1", (context) -> "test2", 200);
		Assertions.assertThat(hookSystem.doAction("test/test1")).hasSize(3).containsExactly("test1", "test2", "test3");
	}

	@Test
	public void test_multiple_result_with_priority_reversed() {
		hookSystem.registerAction("test/test1", (context) -> "test3", 100);
		hookSystem.registerAction("test/test1", (context) -> "test1", 300);
		hookSystem.registerAction("test/test1", (context) -> "test2", 200);
		Assertions.assertThat(hookSystem.doAction("test/test1")).hasSize(3).containsExactly("test3", "test2", "test1");
	}

	@Test
	public void test_filter_reversed() {
		hookSystem.registerFilter("test/list", (context) -> ((List<String>) context.value()).reversed());
		Assertions.assertThat(hookSystem.doFilter("test/list", List.of("1", "2", "3")))
				.containsExactly("3", "2", "1");
	}

	@Test
	public void test_filter_remove() {
		hookSystem.registerFilter("test/list", (FilterContext<List<String>> context) -> {
			context.value().remove("2");
			return context.value();
		});
		Assertions.assertThat(hookSystem.doFilter("test/list", new ArrayList<>(List.of("1", "2", "3"))))
				.containsExactly("1", "3");
	}

	@Test
	void test_action_annotation() {
		var actionObject = new MyActions();
		hookSystem.register(actionObject);
		hookSystem.doAction("test/annotation/action1");
		Assertions.assertThat(actionObject.counter).hasValue(2);
	}
    
    	@Test
	void test_action_scope() {
		var actionObject = new MyActions();
		hookSystem.register(actionObject);
        globalSystem.register(actionObject);
        
		hookSystem.doAction("test/annotation/count");
        Assertions.assertThat(actionObject.counter).hasValue(1);
		globalSystem.doAction("test/annotation/count");
        Assertions.assertThat(actionObject.counter).hasValue(2);
	}

	@Test
	void test_filter_annotations() {
		var myFilters = new MyFilters();
		hookSystem.register(myFilters);
		Assertions.assertThat(hookSystem.doFilter("test/annotation/filter1", new ArrayList<>(List.of("1", "2", "3"))))
				.containsExactly("1", "3");
	}
    
    @Test
	void test_filter_scopes() {
		var myFilters = new MyFilters();
		hookSystem.register(myFilters);
        globalSystem.register(myFilters);

        Assertions.assertThat(hookSystem.doFilter("test/annotation/stringFilter", ""))
                .isEqualTo("requestFilter");
        
        Assertions.assertThat(globalSystem.doFilter("test/annotation/stringFilter", ""))
                .isEqualTo("globalFilter");
	}

	@Test
	void test_action_named_params() {
		hookSystem.register(new MyNamedParamActions());
		Assertions.assertThat(hookSystem.doAction("test/named/action1", Map.of("name", "World", "count", 3)))
				.hasSize(1).containsExactly("Hello World 3");
	}

	@Test
	void test_filter_direct_value() {
		hookSystem.register(new MyDirectValueFilters());
		Assertions.assertThat(hookSystem.doFilter("test/direct/filter1", new ArrayList<>(List.of("1", "2", "3"))))
				.containsExactly("1", "3");
	}

	public class MyFilters {
		@Filter("test/annotation/filter1")
		public List<String> filter(FilterContext<List<String>> context) {
			context.value().remove("2");
			return context.value();
		}
        
        @Filter(value = "test/annotation/stringFilter")
		public String requestFilter(FilterContext<String> context) {
			return "requestFilter";
		}
        
        @Filter(value = "test/annotation/stringFilter", scope = Scope.APPLICATION)
		public String globalFilter(FilterContext<String> context) {
			return "globalFilter";
		}
	}

	public class MyActions {
		private AtomicInteger counter = new AtomicInteger(0);

		@Action("test/annotation/action1")
		public void action1(ActionContext<?> context) {
			counter.incrementAndGet();
		}

		@Action("test/annotation/action1")
		public void action2(ActionContext<?> context) {
			counter.incrementAndGet();
		}
        
        @Action(value = "test/annotation/count", scope = Scope.APPLICATION)
		public void globalAction(ActionContext<?> context) {
			counter.incrementAndGet();
		}
        @Action(value = "test/annotation/count")
		public void requestAction(ActionContext<?> context) {
			counter.incrementAndGet();
		}
	}

	public class MyNamedParamActions {
		@Action("test/named/action1")
		public String greet(@Param("name") String name, @Param("count") Integer count) {
			return "Hello " + name + " " + count;
		}
	}

	public class MyDirectValueFilters {
		@Filter("test/direct/filter1")
		public List<String> filter(List<String> values) {
			values.remove("2");
			return values;
		}
	}
}
