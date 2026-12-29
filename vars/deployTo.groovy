import com.mkobit.libraryexample.BasicScriptStepsLogger
import com.mkobit.libraryexample.BranchPolicy

/**
 * Runs a deployment only when the branch maps to the given environment.
 * Pull request builds and builds without a branch name do not deploy.
 * @param environment the environment to deploy to: production, staging, or development
 * @param body the deployment to run
 */
def call(String environment, Closure body) {
    def log = new BasicScriptStepsLogger(this, 'deployTo')
    if (env.CHANGE_ID || !env.BRANCH_NAME) {
        log.info("Skipping ${environment} deployment: not a branch build")
        return
    }
    def policy = new BranchPolicy(env.BRANCH_NAME)
    if (policy.environment != environment) {
        log.info("Skipping ${environment} deployment: ${env.BRANCH_NAME} deploys to ${policy.environment}")
        return
    }
    log.info("Deploying ${env.BRANCH_NAME} to ${environment}")
    body()
}
