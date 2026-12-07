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

import { AuthFeature, $features } from 'system/features.mjs';

// --- action: no arguments, uses feature context ---
$hooks.registerAction(
	"test",
	(args) => {
		if ($features.has(AuthFeature)) {
			return `Hallo ${$features.get(AuthFeature).username()}`
		}
		return 'Guten Tag'
	}
)

// --- action: single named argument ---
$hooks.registerAction(
	"print_name",
	({name}) => `Hallo ${name}`
)

// --- action: single named argument ---
$hooks.registerAction(
	"print_name_args",
	(args) => `Hallo ${args.name}`
)

// --- action: multiple named arguments ---
$hooks.registerAction(
	"greet",
	({firstName, lastName}) => `${firstName} ${lastName}`
)

// --- action: multiple handlers on same hook (both results collected) ---
$hooks.registerAction("multi/action", (args) => "result1")
$hooks.registerAction("multi/action", (args) => "result2")

// --- action: priority ordering (lower number = earlier execution) ---
$hooks.registerAction("priority/action", (args) => "high", 200)
$hooks.registerAction("priority/action", (args) => "low",  100)

// --- action: no return value → must not appear in results ---
$hooks.registerAction("action/void", (args) => { /* intentionally no return */ })

// --- filter: transform string to uppercase ---
$hooks.registerFilter("filter/upper", (s) => s.toUpperCase())

// --- filter: two chained transforms, priority controls order ---
$hooks.registerFilter("filter/chain", (s) => s + "-A", 100)
$hooks.registerFilter("filter/chain", (s) => s + "-B", 200)

// --- filter: trim whitespace ---
$hooks.registerFilter("filter/trim", (s) => s.trim())
