/*
 * Copyright 2000-2020 JetBrains s.r.o.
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

package com.intellij.rt.coverage.instrumentation.filters.branches;

import com.intellij.rt.coverage.data.JumpData;
import com.intellij.rt.coverage.data.LineData;
import com.intellij.rt.coverage.data.SwitchData;
import com.intellij.rt.coverage.instrumentation.data.InstrumentationData;
import com.intellij.rt.coverage.instrumentation.filters.KotlinUtils;
import com.intellij.rt.coverage.instrumentation.filters.lines.CoverageFilter;
import org.jetbrains.coverage.org.objectweb.asm.Label;
import org.jetbrains.coverage.org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.Map;

/**
 * Filter out generated branch of when statement.
 * There could be an if or switch branch leading to a throw.
 * Alternatively, there could be an if, jumping over the throw.
 */
public class KotlinWhenMappingExceptionFilter extends CoverageFilter {
  private static final String NO_WHEN_BRANCH_EXCEPTION = "kotlin/NoWhenBranchMatchedException";
  private static final String NOTHING_VALUE_EXCEPTION = "kotlin/KotlinNothingValueException";
  private static final String THROW_HELPER_OWNER = "kotlin/internal/ThrowNoWhenBranchMatchedExceptionKt";
  private static final String THROW_HELPER_NAME = "throwNoWhenBranchMatchedException";
  private static final String THROW_HELPER_DESC = "(Ljava/lang/Object;)Ljava/lang/Void;";
  private static final int[] NO_CASES = new int[0];

  private Map<Label, PositionData> myJumpLabels;
  private Map<Label, PositionData> mySwitchLabels;
  private Label myCurrentLabel = null;
  private int myCurrentLine;
  private int myState = 0;
  private Label myJumpLabel;
  private boolean myThrowHelperCalled;

  @Override
  public boolean isApplicable(InstrumentationData context) {
    return KotlinUtils.isKotlinClass(context);
  }

  @Override
  public void visitLineNumber(int line, Label start) {
    super.visitLineNumber(line, start);
    myCurrentLine = line;
  }

  @Override
  public void visitLabel(Label label) {
    super.visitLabel(label);
    myCurrentLabel = label;
    myThrowHelperCalled = false;
    if (myState == 2 && label == myJumpLabel) {
      myContext.removeLastJump();
    }
  }

  @Override
  public void visitJumpInsn(int opcode, Label label) {
    myJumpLabel = label;
    myState = 1;
    myThrowHelperCalled = false;
    if (opcode != Opcodes.GOTO && opcode != Opcodes.JSR) {
      final LineData lineData = myContext.getLineData(myCurrentLine);
      if (lineData != null) {
        if (myJumpLabels == null) myJumpLabels = new HashMap<Label, PositionData>();
        myJumpLabels.put(label, new PositionData(myCurrentLine, lineData.jumpsCount(), NO_CASES));
      }
    }
    super.visitJumpInsn(opcode, label);
  }

  @Override
  public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
    final LineData lineData = myContext.getLineData(myCurrentLine);
    if (lineData != null) {
      if (mySwitchLabels == null) mySwitchLabels = new HashMap<Label, PositionData>();
      mySwitchLabels.put(dflt, new PositionData(myCurrentLine, lineData.switchesCount(), casesLeadingTo(dflt, labels)));
    }
    super.visitTableSwitchInsn(min, max, dflt, labels);
  }

  @Override
  public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
    myThrowHelperCalled = opcode == Opcodes.INVOKESTATIC
        && THROW_HELPER_OWNER.equals(owner)
        && THROW_HELPER_NAME.equals(name)
        && THROW_HELPER_DESC.equals(descriptor);
    if (myThrowHelperCalled) {
      onNoWhenBranchMatched();
    }
  }

  @Override
  public void visitInsn(int opcode) {
    super.visitInsn(opcode);
    if (opcode != Opcodes.POP) {
      myThrowHelperCalled = false;
    }
  }

  @Override
  public void visitTypeInsn(int opcode, String type) {
    super.visitTypeInsn(opcode, type);
    final boolean afterThrowHelper = myThrowHelperCalled;
    myThrowHelperCalled = false;
    if (opcode == Opcodes.NEW && NO_WHEN_BRANCH_EXCEPTION.equals(type)) {
      onNoWhenBranchMatched();
    } else if (!(afterThrowHelper && opcode == Opcodes.NEW && NOTHING_VALUE_EXCEPTION.equals(type))) {
      myState = 0;
    }
  }

  private void onNoWhenBranchMatched() {
    if (myState == 1) {
      myState = 2;
    } else {
      myState = 0;
    }
    final PositionData jumpPosition = myJumpLabels == null ? null : myJumpLabels.get(myCurrentLabel);
    if (jumpPosition != null) {
      final LineData lineData = myContext.getLineData(jumpPosition.myLine);
      if (lineData != null && jumpPosition.myIndex < lineData.jumpsCount()) {
        final JumpData jumpData = lineData.getJumpData(jumpPosition.myIndex);
        if (jumpData != null) {
          jumpData.touchFalseHit();
        }
      }
    }
    final PositionData switchPosition = mySwitchLabels == null ? null : mySwitchLabels.get(myCurrentLabel);
    if (switchPosition != null) {
      final LineData lineData = myContext.getLineData(switchPosition.myLine);
      if (lineData != null && switchPosition.myIndex < lineData.switchesCount()) {
        final SwitchData switchData = lineData.getSwitchData(switchPosition.myIndex);
        if (switchData != null) {
          switchData.touch(-1);
          for (int caseIndex : switchPosition.myCaseIndices) {
            switchData.touch(caseIndex);
          }
        }
      }
    }
  }

  private static int[] casesLeadingTo(Label target, Label[] labels) {
    int count = 0;
    for (Label label : labels) {
      if (label == target) count++;
    }
    final int[] result = new int[count];
    int next = 0;
    for (int i = 0; i < labels.length; i++) {
      if (labels[i] == target) result[next++] = i;
    }
    return result;
  }

  private static class PositionData {
    private final int myLine;
    private final int myIndex;
    private final int[] myCaseIndices;

    private PositionData(int line, int index, int[] caseIndices) {
      myLine = line;
      myIndex = index;
      myCaseIndices = caseIndices;
    }
  }
}
