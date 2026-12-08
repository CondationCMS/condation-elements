package com.condation.elements.messaging.api;

/*-
 * #%L
 * Elements Events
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


/**
 *
 * @author t.marx
 */
public interface Topic {

	public static enum Mode {
		ASYNC, SYNC;
	}
	
	/**
	 * Subscribe to a topic.
	 * 
	 * @param <RT>
	 * @param listener
	 * @param dataType 
	 */
	<T> void subscribe(Listener<T> listener, Class<T> dataType);

	/** Subscribe with a handle that removes the listener when closed. */
	default <T> Subscription subscribeWithHandle(Listener<T> listener, Class<T> dataType) {
		subscribe(listener, dataType);
		return Subscription.NOOP;
	}
	
	/**
	 * Publish a message on the topic with mode.
	 * 
	 * @param object
	 * @param mode 
	 */
	void publish(Object object, Mode mode);
	
	/**
	 * Publish a message on the topic with default mode: Mode.ASYNC
	 * 
	 * @param object
	 */
	default void publish (Object object) {
		publish(object, Topic.Mode.ASYNC);
	}
}
