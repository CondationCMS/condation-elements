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

$hooks.registerAction("system/content/shortcode", ({shortCodes}) => {

	// default namespace (ext) — no parameters
	shortCodes.put("hello", () => "Hello World")

	// default namespace (ext) — destructured parameter
	shortCodes.put("greet", ({name = "stranger"}) => `Hello ${name}`)

	// explicit namespace
	shortCodes.put("theme", "info", () => "theme-info")

	// multiple parameters
	shortCodes.put("full_name", ({firstName, lastName}) => `${firstName} ${lastName}`)

})
