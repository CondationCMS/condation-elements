/*-
 * #%L
 * CMS Extensions
 * %%
 * Copyright (C) 2023 - 2026 CondationCMS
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

import { $hooks } from 'system/hooks.mjs';

// --- template functions ---
$hooks.registerAction("system/template/function", ({functions}) => {

	// no parameters
	functions.put("hello", () => "Hello World")

	// destructured parameter
	functions.put("greet", ({name = "stranger"}) => `Hello ${name}`)

	// multiple parameters
	functions.put("full_name", ({firstName, lastName}) => `${firstName} ${lastName}`)

	// explicit namespace
	functions.put("theme", "version", () => "1.0.0")

})

// --- template components ---
$hooks.registerAction("system/template/component", ({components}) => {

	// no parameters
	components.put("badge", () => "<span class='badge'>badge</span>")

	// destructured parameter
	components.put("alert", ({message = "default"}) => `<div class='alert'>${message}</div>`)

	// explicit namespace
	components.put("theme", "card", ({title}) => `<div class='card'>${title}</div>`)

})
