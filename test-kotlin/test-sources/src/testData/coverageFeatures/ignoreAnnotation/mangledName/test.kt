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

package testData.coverageFeatures.ignoreAnnotation.mangledName

import testData.coverageFeatures.ignoreAnnotation.IgnoreCoverage

// patterns: testData.coverageFeatures.ignoreAnnotation.mangledName.* -excludeAnnotations testData.coverageFeatures.ignoreAnnotation.IgnoreCoverage
// calculate unloaded: true
// classes: TestKt UnusedClass

@JvmInline
value class Size(val value: Int)

// A value class parameter mangles the method name to `foo-<hash>`,
// while its lambdas are named `foo_<hash>$lambda$<n>`
@IgnoreCoverage
fun foo(size: Size) {
    val result = call {
        val doubled = size.value * 2
        doubled + 1
    }
    println(call { result + size.value })
}

object UnusedClass {
    @IgnoreCoverage
    @JvmStatic
    fun foo(size: Size) {
        val result = call {
            val doubled = size.value * 2
            doubled + 1
        }
        println(call { result + size.value })
    }

    @JvmStatic
    fun boo() {
        println("boo") // coverage: NONE
    }
}

fun call(block: () -> Int): Int {
    return block() // coverage: FULL
}

fun main() {
    foo(Size(3)) // coverage: FULL
}
