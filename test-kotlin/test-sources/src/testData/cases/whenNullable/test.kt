/*
 * Copyright 2000-2026 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package testData.cases.whenNullable

enum class Color {
    RED, GREEN // coverage: FULL
}

sealed class Shape                      // coverage: FULL
class Circle : Shape()                  // coverage: FULL
object Empty : Shape()                  // coverage: FULL

fun colorCode(color: Color?): Int =
    when (color) {              // coverage: FULL // branches: 4/4
        Color.RED -> 1          // coverage: FULL
        Color.GREEN -> 2        // coverage: FULL
        null -> 0               // coverage: FULL
    }

fun shapeCode(shape: Shape?): Int =
    when (shape) {              // coverage: FULL
        is Circle -> 1          // coverage: FULL // branches: 2/2
        Empty -> 2              // coverage: FULL // branches: 2/2
        null -> 0               // coverage: FULL
    }

fun main() {
    colorCode(Color.RED)        // coverage: FULL
    colorCode(Color.GREEN)      // coverage: FULL
    colorCode(null)             // coverage: FULL
    shapeCode(Circle())         // coverage: FULL
    shapeCode(Empty)            // coverage: FULL
    shapeCode(null)             // coverage: FULL
}
