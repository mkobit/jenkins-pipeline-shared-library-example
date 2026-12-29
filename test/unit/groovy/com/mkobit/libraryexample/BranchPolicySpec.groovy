package com.mkobit.libraryexample

import spock.lang.Specification
import spock.lang.Unroll

class BranchPolicySpec extends Specification {

    @Unroll
    def "#branch deploys to #environment"() {
        expect:
        new BranchPolicy(branch).environment == environment

        where:
        branch || environment
        'main' || 'production'
        'master' || 'production'
        'release/1.2.3' || 'staging'
        'releases' || 'development'
        'PR-42' || 'development'
        'feature/main' || 'development'
    }
}
