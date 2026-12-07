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

package testData.cases.whenSealed

sealed class Shape                      // coverage: FULL
class Circle(val radius: Int) : Shape() // coverage: FULL
class Square(val side: Int) : Shape()   // coverage: FULL
object Empty : Shape()                  // coverage: FULL

sealed interface Token
object Open : Token                     // coverage: FULL
object Close : Token                    // coverage: FULL

fun area(shape: Shape): Int =
    when (shape) {              // coverage: FULL
        is Circle -> 3          // coverage: FULL // branches: 2/2
        is Square -> 4          // coverage: FULL // branches: 2/2
        Empty -> 0              // coverage: FULL
    }

fun partialArea(shape: Shape): Int =
    when (shape) {              // coverage: FULL
        is Circle -> 3          // coverage: FULL // branches: 2/2
        is Square -> 4          // coverage: PARTIAL // branches: 1/2
        Empty -> 0              // coverage: NONE
    }

fun symbol(token: Token): String =
    when (token) {              // coverage: FULL
        Open -> "("             // coverage: FULL // branches: 2/2
        Close -> ")"            // coverage: FULL
    }

fun main() {
    area(Circle(1))             // coverage: FULL
    area(Square(1))             // coverage: FULL
    area(Empty)                 // coverage: FULL
    partialArea(Circle(1))      // coverage: FULL
    partialArea(Square(1))      // coverage: FULL
    symbol(Open)                // coverage: FULL
    symbol(Close)               // coverage: FULL
}
