import com.mkobit.libraryexample.BasicScriptStepsLogger
import com.mkobit.libraryexample.BuildContext

/**
 * Emits a build notification message with job metadata.
 * On a pull request build, the message also contains the pull request number and title.
 * @param status the build status to notify
 */
def call(String status) {
    def log = new BasicScriptStepsLogger(this, 'notifyBuild')
    def ctx = new BuildContext(this)
    def message = "Build ${status}: ${ctx.jobName} #${ctx.buildNumber} (${ctx.branch})"
    if (ctx.changeId) {
        message += " for PR #${ctx.changeId}: ${ctx.changeTitle}"
    }
    log.info(message)
    echo message
}
