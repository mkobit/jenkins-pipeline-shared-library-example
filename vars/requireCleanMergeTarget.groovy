import com.mkobit.libraryexample.BranchPolicy

/**
 * Fails a pull request build that does not merge into the main branch or a release branch.
 * Does nothing when the build is not for a pull request.
 */
def call() {
    if (!env.CHANGE_ID) {
        return
    }
    def target = env.CHANGE_TARGET ?: ''
    def policy = new BranchPolicy(target)
    if (!policy.main && !policy.release) {
        error("PR #${env.CHANGE_ID} must target the main branch or a release branch, not '${target}'")
    }
}
