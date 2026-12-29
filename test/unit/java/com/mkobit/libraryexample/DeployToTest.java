package com.mkobit.libraryexample;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.codehaus.groovy.runtime.InvokerHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeployToTest extends PipelineTest {

  private int deployments(Map<String, String> env, String environment) {
    var count = new AtomicInteger();
    base.getBinding().setProperty("env", env);
    InvokerHelper.invokeMethod(
        base.loadScript("vars/deployTo.groovy"),
        "call",
        new Object[] {environment, closure(args -> count.incrementAndGet())});
    return count.get();
  }

  @ParameterizedTest
  @CsvSource({
    "main, production, 1",
    "main, staging, 0",
    "release/1.2, staging, 1",
    "release/1.2, production, 0",
    "feature/x, development, 1",
    "feature/x, production, 0"
  })
  void deploysOnlyToTheEnvironmentOfTheBranch(String branch, String environment, int expected) {
    assertEquals(expected, deployments(Map.of("BRANCH_NAME", branch), environment));
  }

  @Test
  void doesNotDeployPullRequests() {
    var env = Map.of("BRANCH_NAME", "PR-42", "CHANGE_ID", "42");
    assertEquals(0, deployments(env, "development"));
  }

  @Test
  void doesNotDeployWithoutBranchName() {
    assertEquals(0, deployments(Map.of(), "development"));
  }
}
