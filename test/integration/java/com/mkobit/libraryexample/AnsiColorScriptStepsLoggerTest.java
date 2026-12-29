package com.mkobit.libraryexample;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition;
import org.jenkinsci.plugins.workflow.job.WorkflowJob;
import org.jenkinsci.plugins.workflow.job.WorkflowRun;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class AnsiColorScriptStepsLoggerTest {

  @Test
  void ansiColorPluginRendersLoggerOutput(JenkinsRule rule) throws Exception {
    var job = rule.createProject(WorkflowJob.class, "ansiColor");
    job.setDefinition(
        new CpsFlowDefinition(
            """
            import com.mkobit.libraryexample.AnsiColorScriptStepsLogger
            ansiColor('xterm') {
              new AnsiColorScriptStepsLogger(this, 'test').info('hello')
            }
            """,
            true));
    WorkflowRun run = rule.buildAndAssertSuccess(job);
    rule.assertLogContains("\u001B[32m[INFO  test] hello\u001B[0m", run);

    try (var client = rule.createWebClient()) {
      var console = client.getPage(run, "console").getWebResponse().getContentAsString();
      assertTrue(
          console.contains("<span style=\"color: #00CD00;\">[INFO  test] hello"),
          "the console page should show the message in green");
    }
  }
}
