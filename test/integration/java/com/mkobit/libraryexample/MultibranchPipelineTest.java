package com.mkobit.libraryexample;

import hudson.model.Result;
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition;
import org.jenkinsci.plugins.workflow.job.WorkflowJob;
import org.jenkinsci.plugins.workflow.job.WorkflowRun;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

/** Sets the variables that GitHub Branch Source supplies, so no GitHub connection is necessary. */
@WithJenkins
class MultibranchPipelineTest {

  private static final String PIPELINE =
      """
      requireConventionalPrTitle()
      requireCleanMergeTarget()
      deployTo('staging') { echo 'deployed to staging' }
      deployTo('production') { echo 'deployed to production' }
      notifyBuild('SUCCESS')
      """;

  private static WorkflowJob pipeline(JenkinsRule rule, String environment) throws Exception {
    var job = rule.createProject(WorkflowJob.class);
    job.setDefinition(new CpsFlowDefinition(environment + PIPELINE, true));
    return job;
  }

  @Test
  void mainBranchDeploysToProductionOnly(JenkinsRule rule) throws Exception {
    WorkflowRun run = rule.buildAndAssertSuccess(pipeline(rule, "env.BRANCH_NAME = 'main'\n"));
    rule.assertLogContains("deployed to production", run);
    rule.assertLogNotContains("deployed to staging", run);
  }

  @Test
  void pullRequestNotifiesWithoutDeployment(JenkinsRule rule) throws Exception {
    var job =
        pipeline(
            rule,
            """
            env.BRANCH_NAME = 'PR-42'
            env.CHANGE_ID = '42'
            env.CHANGE_TITLE = 'feat: add login'
            env.CHANGE_BRANCH = 'feature/login'
            env.CHANGE_TARGET = 'main'
            """);
    WorkflowRun run = rule.buildAndAssertSuccess(job);
    rule.assertLogContains("PR #42: feat: add login", run);
    rule.assertLogNotContains("deployed to", run);
  }

  @Test
  void pullRequestToFeatureBranchFails(JenkinsRule rule) throws Exception {
    var job =
        pipeline(
            rule,
            """
            env.BRANCH_NAME = 'PR-43'
            env.CHANGE_ID = '43'
            env.CHANGE_TITLE = 'feat: add login'
            env.CHANGE_TARGET = 'feature/base'
            """);
    WorkflowRun run = job.scheduleBuild2(0).get();
    rule.assertBuildStatus(Result.FAILURE, run);
    rule.assertLogContains("not 'feature/base'", run);
  }
}
