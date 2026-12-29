package com.mkobit.libraryexample

import spock.lang.Specification
import spock.lang.Unroll

class ConventionalCommitSpec extends Specification {

    @Unroll
    def "'#message' has bump type #bump"() {
        expect:
        ConventionalCommit.parse(message).bumpType == bump

        where:
        message || bump
        'feat: add login' || 'minor'
        'feat(auth): add SSO' || 'minor'
        'fix: check for null' || 'patch'
        'perf: cache results' || 'patch'
        'feat!: new API' || 'major'
        'fix(api)!: drop v1' || 'major'
        'docs: correct a typo' || null
    }

    @Unroll
    def "'#message' is not a conventional commit"() {
        expect:
        ConventionalCommit.parse(message) == null

        where:
        message << ['WIP', 'fix some stuff', '']
    }
}
