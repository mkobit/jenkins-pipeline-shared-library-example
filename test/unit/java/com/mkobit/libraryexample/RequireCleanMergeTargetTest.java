package com.mkobit.libraryexample;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.codehaus.groovy.runtime.InvokerHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RequireCleanMergeTargetTest extends PipelineTest {

  private void run(Map<String, String> env) {
    base.getBinding().setProperty("env", env);
    InvokerHelper.invokeMethod(
        base.loadScript("vars/requireCleanMergeTarget.groovy"), "call", null);
  }

  @Test
  void isNoOpWhenNotOnPr() {
    run(Map.of("BRANCH_NAME", "feature/x"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"main", "master", "release/1.2"})
  void passesForAllowedTarget(String target) {
    run(Map.of("CHANGE_ID", "42", "CHANGE_TARGET", target));
  }

  @Test
  void failsForOtherTarget() {
    var thrown =
        assertThrows(
            Exception.class, () -> run(Map.of("CHANGE_ID", "42", "CHANGE_TARGET", "feature/x")));
    assertTrue(thrown.getMessage().contains("feature/x"), thrown.getMessage());
  }
}
