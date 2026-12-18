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

package com.intellij.rt.coverage.instrumentation.data;

import junit.framework.TestCase;

public class FilteredMethodStorageTest extends TestCase {
  private static final String OWNER = "test.TestKt";

  public void testMangledNameMatchesLambdaPrefix() {
    FilteredMethodStorage storage = new FilteredMethodStorage();
    storage.addIgnoredMethod(OWNER, "foo-Qe3eGUA(I)V");
    assertTrue(storage.isMangledMethodNameRegistered(OWNER, "foo_Qe3eGUA", false));
    assertFalse(storage.isMethodNameRegistered(OWNER, "foo_Qe3eGUA", false));
  }

  /**
   * The hash is URL-safe Base64 and may contain '-' and '_' itself, all '-' are replaced in the lambda name.
   */
  public void testHashContainingDashAndUnderscore() {
    FilteredMethodStorage storage = new FilteredMethodStorage();
    storage.addIgnoredMethod(OWNER, "f20--gEwlVU(I)V");
    storage.addIgnoredMethod(OWNER, "f54-5Ziu1_4(I)V");
    assertTrue(storage.isMangledMethodNameRegistered(OWNER, "f20__gEwlVU", false));
    assertTrue(storage.isMangledMethodNameRegistered(OWNER, "f54_5Ziu1_4", false));
  }

  public void testNoMatch() {
    FilteredMethodStorage storage = new FilteredMethodStorage();
    storage.addIgnoredMethod(OWNER, "foo-Qe3eGUA(I)V");
    storage.addIgnoredMethod(OWNER, "bar(I)V");
    // whole name must match, not a prefix
    assertFalse(storage.isMangledMethodNameRegistered(OWNER, "foo_Qe3e", false));
    assertFalse(storage.isMangledMethodNameRegistered(OWNER, "foo_Qe3eGUA_x", false));
    // not mangled
    assertFalse(storage.isMangledMethodNameRegistered(OWNER, "bar", false));
    // other class
    assertFalse(storage.isMangledMethodNameRegistered("test.OtherKt", "foo_Qe3eGUA", false));
    // other kind of registration
    assertFalse(storage.isMangledMethodNameRegistered(OWNER, "foo_Qe3eGUA", true));
  }

  public void testIncludedMethod() {
    FilteredMethodStorage storage = new FilteredMethodStorage();
    storage.addMethod(OWNER, "foo-Qe3eGUA(I)V", true);
    assertTrue(storage.isMangledMethodNameRegistered(OWNER, "foo_Qe3eGUA", true));
    assertFalse(storage.isMangledMethodNameRegistered(OWNER, "foo_Qe3eGUA", false));
  }
}
